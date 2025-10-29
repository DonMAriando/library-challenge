PROCESO DE DESARROLLO - Como encaré esto

Aquí voy a explicar cómo fui pensando y construyendo esto, porque creo que es importante ver el proceso y no solo el resultado final.


EL PROBLEMA INICIAL

Me dieron como desafío hacer una librería de notificaciones. Al principio pensé "bien, enviar emails y SMS", pero después reflexioné que si lo hacía muy básico iba a quedar muy simple y sin valor real. Así que antes de escribir una línea de código me detuve a pensar qué quería lograr.

Mis objetivos eran:
- Que sea extensible de verdad, no con parches
- Que no dependa de frameworks pesados
- Que alguien pueda agregar un canal nuevo sin romper todo
- Que sea testeable (el código no testeable es un problema serio)
- Que quede prolijo y profesional


PENSANDO LA ARQUITECTURA

En este punto me tomé un tiempo. Sé que es tentador comenzar a escribir código de inmediato, pero siempre termino refactorizando todo después si no pienso bien antes.

Primera pregunta: ¿Qué es un "canal de notificación" conceptualmente?

Es básicamente algo que:
1. Recibe un mensaje
2. Lo valida
3. Lo manda por algún medio
4. Te dice si salió bien o mal

Entonces necesito abstraer eso. Una interfaz NotificationChannel con un método send() básicamente.

Segunda pregunta: ¿Y los proveedores externos (SendGrid, Twilio, etc)?

Claro, cada canal se conecta con un proveedor. Pero el canal no debería saber los detalles de cómo funciona SendGrid internamente. Otra abstracción: NotificationProvider.

Ahí ya empezaba a tener clara la separación de responsabilidades:
- NotificationChannel: lógica del canal (validación, flujo)
- NotificationProvider: conexión con servicio externo
- NotificationService: orquestador que maneja todos los canales

Esto un enfoque SOLID, ya que cuando lo aplicás bien, realmente marca la diferencia.


DECISIONES DE DISEÑO

Una de las primeras decisiones grandes fue: ¿hago que todo sea asíncrono o dejo que el usuario decida?

Pensé: hay casos donde necesitas saber inmediatamente si se envió o no (como por ejemplo, un código de verificación). Y hay otros donde no importa tanto (notificaciones de marketing). Así que decidí dar las dos opciones: send() síncrono y sendAsync() asíncrono.

La otra fue: ¿qué hago con los errores?

Los errores pueden ser por mil cosas: provider caído, credenciales mal, validación falló, timeout, etc. No quería tirar exceptions para todo porque se vuelve complicado de manejar. Así que armé un NotificationResult que encapsula el resultado (success/failure) y un mensaje descriptivo. Más limpio.

Después vino el tema de los reintentos. Obviamente si falla algo quieres reintentarlo, pero no indefinidamente. Aquí implementé un RetryPolicy configurable con backoff exponencial. Por defecto reintentas 3 veces, pero se puede configurar.


USANDO IA COMO HERRAMIENTA

Aquí viene algo importante: usé IA (Claude específicamente) como herramienta para acelerar algunas partes. Pero no fue un "que la IA haga todo", sino más bien para generar boilerplate y para discutir ideas.

Por ejemplo:
- Le pedí que me genere la estructura inicial de clases
- Le pasé bocetos de las interfaces y le pedí feedback
- Le pedí que escribiera el código de ValidationUtils porque validar emails con regex es tedioso

Pero SIEMPRE revisé todo el código. Hubo varias cosas que la IA generó que no me gustaron y las cambié.

Un caso concreto: la primera versión del NotificationService que generó tenía los canales en una List. Le indiqué que debía ser un Map con el nombre del canal como key porque de lo contrario hay que buscar linealmente. Me generó la versión con Map.

Otro caso: el RetryPolicy original no tenía backoff exponencial, solo delay fijo. Eso lo agregué yo porque me parece más inteligente.

Básicamente la IA es como un junior developer muy rápido: hace mucho trabajo mecánico, pero necesitas dirigirla y revisar lo que hace.


ITERACIONES Y CAMBIOS

Primera versión: Tenía todo en un solo paquete. Era muy desorganizado.

Cambio: Organicé en paquetes por responsabilidad:
- core: las abstracciones principales
- channels: implementaciones de canales
- providers: implementaciones de providers
- retry: lógica de reintentos
- validation: validaciones
- examples: ejemplos de uso

Segunda iteración: Los mensajes eran mutables.

Cambio: Los hice inmutables con builder pattern. Esto fue por dos razones:
1. Thread safety viene gratis
2. Evitas bugs como "alguien modificó el mensaje después de crearlo"

Tercera iteración: La primera versión de AbstractNotificationChannel estaba muy acoplada.

Cambio: Refactoricé para que use el RetryPolicy inyectado. Dependency Inversion en serio.

Cuarta iteración: No tenía ningún tipo de logging.

Cambio: Agregué java.util.logging. Es básico pero hace el trabajo. Consideré usar SLF4J pero preferí no agregar dependencias externas.


EL PROCESO DE IMPLEMENTACIÓN

- Armé las interfaces principales (NotificationChannel, NotificationProvider)
- Implementé NotificationMessage con builder
- Implementé NotificationResult con builder
- Escribí tests básicos para estas clases
- Implementé AbstractNotificationChannel con la lógica de retry
- Implementé EmailChannel, SmsChannel, PushChannel
- Escribí tests para cada canal

El RetryPolicy me llevó un rato porque quería que fuera flexible pero simple de usar. Lo refactoricé como 3 veces hasta que me convenció.

- Implementé los providers mock (SendGridProvider, TwilioProvider, FCMProvider)
- Implementé NotificationService con builder
- Tests del servicio completo

En este punto me di cuenta que necesitaba mejor manejo de errores cuando un canal no existe. Agregué validación y mensajes descriptivos.

- Implementé ValidationUtils con IA
- Agregué broadcast() y broadcastAsync()
- QuickStartExample.java

La documentación la escribí yo conceptualmente y le pedí a la IA que me ayude con el formateo y con agregar más ejemplos.


COSAS QUE CORREGÍ DE LA IA

La IA tiende a:
1. Ser muy verbosa en los comentarios (los simplifiqué)
2. No usar final en los campos (lo agregué donde correspondía)
3. No validar inputs adecuadamente (agregué más validaciones)
4. Generar nombres genéricos tipo "manager" o "handler" (los hice más específicos)
5. No pensar en thread safety (revisé todo con ese ojo)


DECISIONES TÉCNICAS IMPORTANTES

Por qué usé interfaces en vez de clases abstractas en algunos lugares:
- Las interfaces son más flexibles
- Java no tiene herencia múltiple
- Quería que alguien pueda implementar NotificationProvider sin heredar nada

Por qué AbstractNotificationChannel es abstracto y no interfaz:
- Necesitaba compartir la lógica de retry y logging
- Template Method pattern funciona mejor con clases abstractas

Por qué no usé CompletableFuture.supplyAsync() con un Executor custom:
- Para mantenerlo simple
- El ForkJoinPool común es suficiente para este caso
- Si alguien necesita un executor específico puede wrapearlo

Por qué no agregué dependencias externas (aparte de testing):
- Quería que sea liviano
- Que no haya conflictos de dependencias con otros proyectos
- Java stdlib es suficiente para esto

Por qué usé Builder pattern extensivamente:
- La API queda más legible
- Es type-safe
- Evitas constructores con 10 parámetros
- Es el patrón que esperarías en una librería moderna de Java


EMPAQUETADO Y DISTRIBUCIÓN

Esto fue lo último. El pom.xml inicial era muy básico y no servía para distribuir la librería.

Lo mejoré con:
- maven-source-plugin para generar sources JAR
- maven-javadoc-plugin para generar javadoc JAR
- maven-jar-plugin bien configurado con metadata

