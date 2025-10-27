# 🚀 Quick Start Guide

## Instalación

1. **Clonar el repositorio:**
```bash
git clone <repository-url>
cd library
```

2. **Compilar el proyecto:**
```bash
mvn clean install
```

3. **Ejecutar tests:**
```bash
mvn test
```

## Uso Básico

### 1. Configuración Simple

```java
import com.notification.core.*;
import com.notification.channels.*;
import com.notification.providers.*;

// Crear el servicio con canales
NotificationService service = NotificationService.builder()
    .addChannel("email", new EmailChannel(
        new SendGridProvider("API_KEY", "from@example.com")
    ))
    .addChannel("sms", new SmsChannel(
        new TwilioProvider("SID", "TOKEN", "+1234567890")
    ))
    .build();
```

### 2. Enviar Notificaciones

```java
// Crear mensaje
NotificationMessage message = NotificationMessage.builder()
    .to("user@example.com")
    .subject("Welcome!")
    .body("Thank you for signing up!")
    .build();

// Enviar
NotificationResult result = service.send("email", message);

if (result.isSuccess()) {
    System.out.println("✓ Sent!");
} else {
    System.out.println("✗ Error: " + result.getMessage());
}
```

### 3. Envío Asíncrono

```java
service.sendAsync("email", message)
    .thenAccept(result -> {
        System.out.println("Result: " + result.getMessage());
    });
```

### 4. Broadcast

```java
Map<String, NotificationResult> results = service.broadcast(
    new String[]{"email", "sms", "push"},
    message
);
```

## Ejemplos Completos

Ver `src/main/java/com/notification/examples/QuickStartExample.java` para más ejemplos.

## Configuración Avanzada

### Retry Policy Personalizada

```java
RetryPolicy customRetry = RetryPolicy.builder()
    .maxAttempts(5)
    .delayMillis(1000)
    .backoffMultiplier(2.0)
    .build();

EmailChannel channel = new EmailChannel(provider, customRetry);
```

### Metadata en Mensajes

```java
NotificationMessage message = NotificationMessage.builder()
    .to("user@example.com")
    .body("Your code is: 123456")
    .addMetadata("priority", "high")
    .addMetadata("category", "security")
    .build();
```

## Testing

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar un test específico
mvn test -Dtest=EmailChannelTest

# Con coverage
mvn test jacoco:report
```

## Troubleshooting

### Problema: Tests fallan con "UnnecessaryStubbingException"
**Solución:** Ya está resuelto con `@MockitoSettings(strictness = Strictness.LENIENT)`

### Problema: Provider no está listo
**Solución:** Verificar que las credenciales del provider sean válidas

### Problema: Validación falla
**Solución:** Revisar formato de email/phone en el mensaje

## Próximos Pasos

1. ✅ Leer la documentación completa en `README.md`
2. ✅ Explorar ejemplos en `src/main/java/com/notification/examples/`
3. ✅ Revisar arquitectura en `AI_PROCESS.md`
4. ✅ Contribuir siguiendo `CONTRIBUTING.md`

---

**¿Preguntas?** Consulta el `README.md` principal o abre un issue.

