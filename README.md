NOTIFICATION LIBRARY

Bueno, básicamente esto es una librería de notificaciones para Java que armé. La idea era hacer algo que no dependiera de ningún framework específico y que fuera fácil de extender. No quería que quedara acoplado a Spring ni a nada, solo Java puro para que lo puedas usar donde quieras.


QUE TRAE

La librería te deja enviar notificaciones por varios canales: email, SMS y push notifications. Lo bueno es que podés agregar los canales que quieras sin tocar el código existente, que era justamente uno de los objetivos.

También tiene reintentos automáticos cuando algo falla, validación de los mensajes antes de enviarlos para no mandar cualquier cosa, y podés enviar de forma síncrona o asíncrona según lo que necesites. Además tiene una opción de broadcast para mandar el mismo mensaje por varios canales al mismo tiempo.

Lo armé siguiendo los principios SOLID y con varios patrones de diseño porque me gusta que el código quede prolijo y mantenible. Y lo más importante, todo es testeable con Mockito.


COMO EMPEZAR

Lo primero es configurar el servicio con los canales que quieras usar. Por ejemplo:

    import com.notification.core.*;
    import com.notification.channels.*;
    import com.notification.providers.*;

    NotificationService service = NotificationService.builder()
        .addChannel("email", new EmailChannel(
            new SendGridProvider("YOUR_API_KEY", "noreply@example.com")
        ))
        .addChannel("sms", new SmsChannel(
            new TwilioProvider("SID", "TOKEN", "+1234567890")
        ))
        .addChannel("push", new PushChannel(
            new FCMProvider("SERVER_KEY", "PROJECT_ID")
        ))
        .build();

Después para enviar una notificación es así de simple:

    NotificationMessage message = NotificationMessage.builder()
        .to("user@example.com")
        .subject("Welcome!")
        .body("Thanks for joining us!")
        .build();

    NotificationResult result = service.send("email", message);

    if (result.isSuccess()) {
        System.out.println("Se envió correctamente!");
    }

Si querés hacerlo asíncrono:

    service.sendAsync("email", message)
        .thenAccept(result -> {
            System.out.println("Result: " + result.getMessage());
        });

Y para mandar por varios canales a la vez:

    Map<String, NotificationResult> results = service.broadcast(
        new String[]{"email", "sms", "push"},
        message
    );

    results.forEach((channel, result) -> 
        System.out.println(channel + ": " + result.getMessage())
    );


COMO ESTA ARMADO

Traté de seguir los principios SOLID lo mejor posible. Cada clase tiene una sola responsabilidad: NotificationChannel maneja el envío por un canal específico, NotificationProvider se conecta con los servicios externos tipo SendGrid o Twilio, RetryPolicy maneja los reintentos, y ValidationUtils tiene las validaciones.

El tema de Open/Closed lo resolví haciendo que sea súper fácil agregar nuevos canales sin tocar nada del código existente. Solo tenés que implementar la interfaz NotificationChannel o extender de AbstractNotificationChannel y listo.

Para Liskov Substitution, todos los canales son intercambiables porque implementan la misma interfaz, lo mismo con los providers. No importa si usás SendGrid o Mailgun, desde afuera se usan igual.

Interface Segregation lo cumplí manteniendo las interfaces bien chiquitas y específicas, nadie depende de métodos que no usa.

Y Dependency Inversion está en todos lados, todo depende de abstracciones en vez de implementaciones concretas.

La estructura general es así:

NotificationService es como una fachada que simplifica todo
|
+-- NotificationChannel (interfaz)
|       +-- EmailChannel
|       +-- SmsChannel
|       +-- PushChannel
|
+-- NotificationProvider (interfaz)
|       +-- SendGridProvider
|       +-- TwilioProvider
|       +-- FCMProvider
|
+-- RetryPolicy
+-- ValidationUtils


AGREGAR UN CANAL NUEVO

Esto es lo copado de la arquitectura. Supongamos que querés agregar Telegram. Primero creás el provider:

    public class TelegramProvider implements NotificationProvider {
        private final String botToken;

        public TelegramProvider(String botToken) {
            this.botToken = botToken;
        }

        @Override
        public NotificationResult send(NotificationMessage message) throws Exception {
            // Acá implementás la llamada a la API de Telegram
            return NotificationResult.success("Sent via Telegram");
        }

        @Override
        public String getProviderName() {
            return "Telegram";
        }

        @Override
        public boolean isReady() {
            return botToken != null && !botToken.isEmpty();
        }
    }

Después el canal:

    public class TelegramChannel extends AbstractNotificationChannel {
        
        public TelegramChannel(NotificationProvider provider) {
            super(provider, RetryPolicy.defaultPolicy());
        }

        @Override
        public NotificationResult validate(NotificationMessage message) {
            if (message.getTo() == null || message.getTo().isEmpty()) {
                return NotificationResult.failure("Chat ID is required");
            }
            return NotificationResult.success("Valid");
        }

        @Override
        public String getChannelType() {
            return "telegram";
        }
    }

Y ya lo podés usar:

    NotificationService service = NotificationService.builder()
        .addChannel("telegram", new TelegramChannel(
            new TelegramProvider("YOUR_BOT_TOKEN")
        ))
        .build();

    service.send("telegram", message);

Listo, no tocaste ni una línea del código existente. Eso es lo que me gusta.


REINTENTOS CONFIGURABLES

Por defecto viene con una política de reintentos pero podés configurar la tuya:

    RetryPolicy customPolicy = RetryPolicy.builder()
        .maxAttempts(5)              // maximo 5 intentos
        .delayMillis(1000)           // espera 1 segundo entre intentos
        .backoffMultiplier(2.0)      // duplica el delay cada vez
        .build();

    EmailChannel channel = new EmailChannel(provider, customPolicy);

Esto hace que:
- Intento 1 falla -> espera 1000ms
- Intento 2 falla -> espera 2000ms
- Intento 3 falla -> espera 4000ms
- Intento 4 falla -> espera 8000ms
- Intento 5 falla -> retorna error final

Es backoff exponencial básicamente.


VALIDACIONES

Cada canal tiene sus propias validaciones:

Para Email:
- Valida que el formato del email sea correcto (cumple con RFC)
- Chequea que el body no esté vacío

Para SMS:
- El número tiene que estar en formato E.164 (+[country][number])
- Máximo 1600 caracteres
- Body no vacío

Para Push:
- Tiene que tener device token
- El token debe tener mínimo 10 caracteres
- Body no vacío


TESTING

Todo es testeable con Mockito porque trabajé con interfaces. Un ejemplo:

    @Test
    void testEmailSendSuccess() throws Exception {
        // Armo un mock del provider
        NotificationProvider provider = mock(NotificationProvider.class);
        when(provider.isReady()).thenReturn(true);
        when(provider.send(any())).thenReturn(NotificationResult.success("Sent"));
        
        EmailChannel channel = new EmailChannel(provider);
        
        NotificationMessage message = NotificationMessage.builder()
            .to("test@example.com")
            .body("Test")
            .build();

        NotificationResult result = channel.send(message);

        assertTrue(result.isSuccess());
        verify(provider, times(1)).send(message);
    }

Para correr los tests:

    mvn test


REQUISITOS

Necesitás Java 11 o superior y Maven 3.6 en adelante. Nada más.


COMPILAR E INSTALAR

Es bastante directo:

    mvn clean install

Esto te va a generar:
- target/notification-library-1.0.0.jar (el JAR principal)
- target/notification-library-1.0.0-sources.jar (con el código fuente)
- target/notification-library-1.0.0-javadoc.jar (la documentación)

Y lo instala en tu repositorio Maven local (en ~/.m2/repository o %USERPROFILE%\.m2\repository en Windows).

Para usarlo en otro proyecto, agregás esto a tu pom.xml:

    <dependency>
        <groupId>com.notification</groupId>
        <artifactId>notification-library</artifactId>
        <version>1.0.0</version>
    </dependency>


DEPENDENCIAS

Solo tiene dependencias para testing, en runtime no necesita nada externo:

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter-api</artifactId>
            <version>5.9.3</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>5.3.1</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

Es Java puro, sin dependencias de runtime. Eso era importante para mí.


PATRONES DE DISEÑO

Usé varios patrones:

1. Builder Pattern: Para construir NotificationService y NotificationMessage de forma fluida
2. Factory Pattern: NotificationService actúa como factory de canales
3. Strategy Pattern: Los diferentes providers implementan la misma interfaz
4. Template Method: AbstractNotificationChannel define el flujo general, las subclases implementan los detalles
5. Facade Pattern: NotificationService simplifica el acceso a todos los canales

No los usé solo porque sí, cada uno tiene un propósito específico que resuelve un problema real del diseño.


THREAD SAFETY

NotificationMessage y NotificationResult son inmutables, así que no hay drama con threads.

NotificationService es thread-safe porque el mapa interno de canales no se puede modificar después de construirlo.

Las operaciones asíncronas usan CompletableFuture que ya es thread-safe de por sí.


LOGGING

La librería usa java.util.logging para los logs. Vas a ver cosas como:

    INFO: Sending notification via email to user@example.com
    INFO: Notification sent successfully via email
    WARNING: Validation failed: Invalid email format
    SEVERE: Provider SendGrid is not ready

Podés configurar el nivel de logging según lo que necesites.


