# notifications-lib – Backend Challenge

Librería modular para el envío de notificaciones **Email, SMS y Push**, diseñada con principios de **código limpio**, **separación de responsabilidades** y **alta extensibilidad**.  
Incluye un módulo **demo ejecutable** para facilitar la validación funcional y técnica del reto.

---

## Alcance del reto y decisiones tomadas

Al analizar el reto, el objetivo principal fue construir una solución:

- Clara de entender
- Fácil de extender
- Simple de validar
- Orientada a buenas prácticas de diseño

Se priorizó **calidad de diseño y mantenibilidad** por encima de complejidad innecesaria.

### Decisiones de diseño

- Se utilizó **arquitectura hexagonal (ports & adapters)** para desacoplar completamente el core de la librería de las implementaciones concretas de proveedores.
- La solución fue **modularizada dentro del mismo repositorio** para simular el consumo real de la librería, sin necesidad de crear un repositorio adicional solo para la demo.
- El enrutamiento de notificaciones se implementó mediante **resolución dinámica basada en el tipo de notificación**, utilizando un `ChannelsRegistry` que mapea cada `Notification` con su `NotificationChannel`.
- Este enfoque permite aplicar el patrón **Strategy**, donde cada canal encapsula su lógica, validaciones y manejo de errores.
- Se utilizó una **`sealed interface` para `Notification`**, limitando explícitamente los tipos de notificación soportados y evitando extensiones no controladas.
- Para el manejo de resultados se optó por un objeto **`NotificationResult`**, evitando el uso de excepciones como control de flujo, especialmente en escenarios batch.
- Se incluyó un **módulo demo** y soporte **Docker** para facilitar la ejecución y validación del reto.

---

## Estructura del proyecto



## Estructura del proyecto

```
notifications-parent
├── notifications-lib        # Librería principal
│   ├── application
│   ├── domain
│   ├── infrastructure
│   └── test
│
├── notifications-core       # Demo ejecutable
│   ├── src/main/java
│   ├── src/main/resources
│   └── docker
│
└── pom.xml                  # Parent POM
```

### ¿Por qué está modularizado?

La separación en módulos no es obligatoria, pero se realizó para:

- Simular el consumo real de la librería.
- Facilitar la ejecución del reto sin crear múltiples repositorios.
- Mantener el core desacoplado del runtime.

## Arquitectura utilizada

**Arquitectura hexagonal**

- **Domain**  
  Modelos, contratos y resultados (`Notification`, `NotificationResult`).

- **Application**  
  Orquestación de casos de uso (`NotificationSender`, envío async y batch).

- **Infrastructure**  
  Implementaciones concretas de canales y proveedores (Email, SMS, Push).

El core de la librería **no depende** de infraestructura concreta.

---

##  Patrones de diseño utilizados

### Creacionales
- **Builder**  
  `NotificationConfig` para construir el sender configurado.

### Estructurales
- **Adapter**  
  Providers externos (Mailgun, Twilio, FCM).
- **Registry**  
  `ChannelsRegistry` para resolver canales dinámicamente.

### Comportamiento
- **Strategy**  
  Cada canal (`EmailChannel`, `SmsChannel`, `PushChannel`) encapsula su lógica.
- **Command-like**  
  Cada tipo de notificación es un objeto que representa una acción.
- **Fail-fast Validation**  
  Validadores por canal con errores explícitos.

---
## Proveedores soportados (simulados)

> Los proveedores están implementados a modo de simulación para el reto.

- **Email**
    - Mailgun
    - SendGrid
- **SMS**
    - Twilio
- **Push**
    - Firebase Cloud Messaging (FCM)

---

## Instalación / Uso como librería

### Dependencia Maven
Agrega la siguiente dependencia en el proyecto consumidor:
```xml
<dependency>
    <groupId>com.notifications</groupId>
    <artifactId>notifications-lib</artifactId>
    <version>1.0.0</version>
</dependency>
```
---
Ejemplo básico de uso de la librería desde un proyecto consumidor:
```java
NotificationSender sender = NotificationConfig.builder()
.withEmail(new MailgunEmailProvider("API_KEY"))
.withSms(new TwilioSmsProvider("SID", "TOKEN"))
.withPush(new FcmPushProvider("SERVER_KEY"))
.buildSender();

sender.send(new EmailNotification(
"user@gmail.com",
"Welcome",
"Hello from notifications-lib-core"
));
```
Este ejemplo muestra la configuración de los canales soportados y el envío de una
notificación de tipo Email. El mismo flujo aplica para SMS y Push.
---

## Testing

- **JUnit 5**
- **Mockito**
- Pruebas unitarias enfocadas en validación y manejo de errores.


---

## Ejecutar con Docker

### Build - en la raiz del proyecto ejecutar el siguiente comando para construir la imagen
```bash
docker build -t notifications-core -f notifications-core/docker/Dockerfile .
```


### Run - para el ejemplo deje los escenarios listos a probar y son los siguientes: 
```bash
docker run --rm -e DEMO_MODE=sync  notifications-core
docker run --rm -e DEMO_MODE=async notifications-core
docker run --rm -e DEMO_MODE=batch notifications-core
docker run --rm -e DEMO_MODE=all   notifications-core
```

---

## Logging

- La librería depende de `slf4j-api`.
- Log4j2 está configurado exclusivamente en el módulo demo.

---
##  Seguridad y Credenciales
1. No se hardcodeo valores de conexion para las credenciales dentro de la libreria 
2. En un escenario real se recomienda el uso de SecretsManagers(KeyVault, SecretManager, HashicorpVault, etc)
---
##  Extensibilidad
Agregar un nuevo tipo de Notificacion:
1. Crear un nuevo tipo de `Notification`.
2. Implementar `NotificationChannel<T>`.
3. Registrar el canal en `NotificationConfig`.

---

## Autor
**Manuel Cardoza**  
Senior Java Backend Developer

Especialista en diseño y desarrollo de soluciones backend robustas, escalables y orientadas a arquitectura limpia, con experiencia en microservicios, integración de sistemas, mensajería, cloud y buenas prácticas de ingeniería de software.