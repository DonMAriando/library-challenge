# 📬 Notification Library

Una librería de notificaciones **agnóstica de frameworks**, **extensible** y **robusta** para Java, diseñada siguiendo principios **SOLID** y patrones de diseño profesionales.

## 🎯 Características Principales

- ✅ **Multi-canal**: Email, SMS, Push notifications
- ✅ **Extensible**: Fácil agregar nuevos canales y proveedores
- ✅ **Sin dependencias de frameworks**: Java puro
- ✅ **Async/Sync**: Soporte para envío síncrono y asíncrono
- ✅ **Retry Policy**: Reintentos configurables con backoff exponencial
- ✅ **Validación robusta**: Validación por canal antes de enviar
- ✅ **Broadcast**: Envío a múltiples canales simultáneamente
- ✅ **Type-safe**: API fluida con Builder pattern
- ✅ **Testing**: 100% testeable con Mockito
- ✅ **Logging**: Sistema de logging integrado

## 🚀 Quick Start

### 1. Configuración Básica

```java
import com.notification.core.*;
import com.notification.channels.*;
import com.notification.providers.*;

// Configurar el servicio con múltiples canales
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
```

### 2. Enviar Notificación

```java
// Crear mensaje
NotificationMessage message = NotificationMessage.builder()
    .to("user@example.com")
    .subject("Welcome!")
    .body("Thanks for joining us!")
    .build();

// Enviar
NotificationResult result = service.send("email", message);

if (result.isSuccess()) {
    System.out.println("✓ Sent successfully!");
}
```

### 3. Envío Asíncrono

```java
service.sendAsync("email", message)
    .thenAccept(result -> {
        System.out.println("Result: " + result.getMessage());
    });
```

### 4. Broadcast a Múltiples Canales

```java
Map<String, NotificationResult> results = service.broadcast(
    new String[]{"email", "sms", "push"},
    message
);

results.forEach((channel, result) -> 
    System.out.println(channel + ": " + result.getMessage())
);
```

## 🏗️ Arquitectura

### Diseño Basado en Principios SOLID

#### 1. **Single Responsibility**
- Cada clase tiene una única responsabilidad bien definida
- `NotificationChannel`: Maneja el envío por un canal específico
- `NotificationProvider`: Conecta con servicios externos
- `RetryPolicy`: Gestiona lógica de reintentos
- `ValidationUtils`: Validaciones específicas por tipo

#### 2. **Open/Closed**
- Abierto para extensión, cerrado para modificación
- Agregar un nuevo canal no requiere modificar código existente
- Solo implementar `NotificationChannel` o extender `AbstractNotificationChannel`

#### 3. **Liskov Substitution**
- Todos los canales son intercambiables vía `NotificationChannel`
- Todos los providers son intercambiables vía `NotificationProvider`

#### 4. **Interface Segregation**
- Interfaces pequeñas y específicas
- Los clientes no dependen de métodos que no usan

#### 5. **Dependency Inversion**
- Depende de abstracciones, no de implementaciones concretas
- `AbstractNotificationChannel` depende de `NotificationProvider` (interfaz)

### Diagrama de Componentes

```
NotificationService (Facade)
    │
    ├─► NotificationChannel (Interface)
    │       ├─► EmailChannel
    │       ├─► SmsChannel
    │       └─► PushChannel
    │
    ├─► NotificationProvider (Interface)
    │       ├─► SendGridProvider
    │       ├─► TwilioProvider
    │       └─► FCMProvider
    │
    ├─► RetryPolicy
    └─► ValidationUtils
```

## 📦 Agregar un Nuevo Canal

Ejemplo: Canal de Telegram

### 1. Crear el Provider

```java
public class TelegramProvider implements NotificationProvider {
    private final String botToken;

    public TelegramProvider(String botToken) {
        this.botToken = botToken;
    }

    @Override
    public NotificationResult send(NotificationMessage message) throws Exception {
        // Implementar lógica de envío a Telegram API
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
```

### 2. Crear el Channel

```java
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
```

### 3. Usar el Nuevo Canal

```java
NotificationService service = NotificationService.builder()
    .addChannel("telegram", new TelegramChannel(
        new TelegramProvider("YOUR_BOT_TOKEN")
    ))
    .build();

service.send("telegram", message);
```

¡Listo! Sin modificar código existente. 🎉

## 🔄 Retry Policy Configurable

```java
RetryPolicy customPolicy = RetryPolicy.builder()
    .maxAttempts(5)              // Máximo 5 intentos
    .delayMillis(1000)           // Esperar 1s entre intentos
    .backoffMultiplier(2.0)      // Duplicar delay cada vez
    .build();

EmailChannel channel = new EmailChannel(provider, customPolicy);
```

**Comportamiento:**
- Intento 1: falla → espera 1000ms
- Intento 2: falla → espera 2000ms
- Intento 3: falla → espera 4000ms
- Intento 4: falla → espera 8000ms
- Intento 5: falla → retorna error final

## ✅ Validaciones por Canal

### Email
- ✓ Formato de email válido (RFC compliant)
- ✓ Body no vacío

### SMS
- ✓ Número en formato E.164 (`+[country][number]`)
- ✓ Máximo 1600 caracteres
- ✓ Body no vacío

### Push
- ✓ Device token presente
- ✓ Longitud mínima del token (10 chars)
- ✓ Body no vacío

## 🧪 Testing

Todos los componentes son fácilmente testeables con Mockito:

```java
@Test
void testEmailSendSuccess() throws Exception {
    // Arrange
    NotificationProvider provider = mock(NotificationProvider.class);
    when(provider.isReady()).thenReturn(true);
    when(provider.send(any())).thenReturn(NotificationResult.success("Sent"));
    
    EmailChannel channel = new EmailChannel(provider);
    
    NotificationMessage message = NotificationMessage.builder()
        .to("test@example.com")
        .body("Test")
        .build();

    // Act
    NotificationResult result = channel.send(message);

    // Assert
    assertTrue(result.isSuccess());
    verify(provider, times(1)).send(message);
}
```

### Ejecutar Tests

```bash
mvn test
```

## 📋 Requisitos

- Java 11 o superior
- Maven 3.6+

## 📦 Dependencias

```xml
<dependencies>
    <!-- Testing only -->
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
```

**Sin dependencias de runtime** - Java puro.

## 🎨 Patrones de Diseño Utilizados

1. **Builder Pattern**: `NotificationService.builder()`, `NotificationMessage.builder()`
2. **Factory Pattern**: `NotificationService` actúa como factory de canales
3. **Strategy Pattern**: Diferentes providers implementan la misma interfaz
4. **Template Method**: `AbstractNotificationChannel` define el flujo, subclases implementan detalles
5. **Facade Pattern**: `NotificationService` simplifica el acceso a múltiples canales

## 🔒 Thread Safety

- `NotificationMessage` es **inmutable**
- `NotificationResult` es **inmutable**
- `NotificationService` es **thread-safe** (mapa interno inmutable post-construcción)
- Operaciones async utilizan `CompletableFuture`

## 📊 Logging

La librería usa `java.util.logging` para logging:

```java
INFO: Sending notification via email to user@example.com
INFO: Notification sent successfully via email
WARNING: Validation failed: Invalid email format
SEVERE: Provider SendGrid is not ready
```

Configurar nivel de logging según necesidad.

## 🚀 Roadmap

- [ ] Soporte para templates
- [ ] Circuit Breaker pattern
- [ ] Metrics y monitoring
- [ ] Rate limiting
- [ ] Queue-based processing
- [ ] Webhook callbacks
- [ ] Multi-tenancy support

## 🤝 Contribuir

1. Fork el repositorio
2. Crear feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit cambios (`git commit -m 'Add amazing feature'`)
4. Push al branch (`git push origin feature/AmazingFeature`)
5. Abrir Pull Request

## 👨‍💻 Autor

Desarrollado como parte de un desafío técnico de backend, demostrando:
- Arquitectura limpia
- Principios SOLID
- Patrones de diseño
- Testing profesional
- Documentación completa

---