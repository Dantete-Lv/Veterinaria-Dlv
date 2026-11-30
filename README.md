# Patitas Felices — Microservicios

Sistema de gestión veterinaria desarrollado como proyecto académico para la materia **Microservicios y APIs Escalables — Universidad de Palermo, 2026**.

El proyecto evoluciona desde una arquitectura monolítica hacia una arquitectura distribuida basada en microservicios, utilizando Spring Boot, Spring Cloud, Maven y MySQL.

## 1. Tecnologías utilizadas

- Java 21
- Spring Boot 4.1.1
- Spring Cloud 2025.1.3
- Maven (multi-módulo)
- Spring Data JPA
- MySQL
- Spring Security
- JSON Web Token (JWT) con JJWT 0.12.6
- BCrypt para codificación de contraseñas
- Spring Cloud Netflix Eureka
- Spring Cloud Config
- Spring Cloud OpenFeign
- Spring Cloud Gateway (WebFlux)
- Resilience4j
- Spring Boot Actuator
- Swagger / OpenAPI

## 2. Arquitectura del proyecto

El sistema utiliza una arquitectura de microservicios con separación de responsabilidades mediante el patrón **Hexagonal Architecture (Ports & Adapters)**.

Cada microservicio representa un contexto delimitado (*Bounded Context*) y administra sus propios datos.

### Estructura general

```text
patitas-felices/
│
├── pom.xml
│
├── ms-dueno/
├── ms-mascota/
├── ms-veterinario/
├── ms-turno/
├── ms-auth/
│
├── api-gateway/
├── config-server/
└── eureka-server/
```

### Arquitectura hexagonal

Los microservicios de negocio organizan sus componentes en tres capas:

```text
com.patitas.<servicio>/
│
├── domain/
│   ├── model/
│   ├── exception/
│   └── port/
│       ├── in/
│       └── out/
│
├── application/
│
└── adapter/
    ├── in/
    │   └── web/
    │       └── dto/
    │
    └── out/
        └── persistence/
```

**Responsabilidades:**

- **Domain:** contiene las entidades, excepciones y contratos (puertos) del dominio.
- **Application:** implementa los casos de uso y coordina las operaciones mediante los puertos.
- **Adapters:** conectan la aplicación con el exterior, mediante controladores REST, DTOs, persistencia y clientes HTTP.

### Dependency Rule

Las dependencias deben apuntar hacia el interior de la arquitectura.

El dominio no debe depender de los adaptadores ni de los frameworks externos. Los adaptadores implementan los contratos definidos por los puertos.

### Por qué el controller usa la interfaz y no la implementación

`DuenioController` (y el resto de los controllers) depende únicamente de la interfaz `DuenioService`, que es el puerto de entrada del dominio, y no de `DuenioServiceImpl`.

Esto respeta la Dependency Rule: los adaptadores conocen los puertos del dominio, nunca las implementaciones de la capa de aplicación. De esta forma la lógica de negocio puede cambiarse o testearse sin tocar el adaptador web, y el controller trabaja solo con los DTO (`DuenioRequest` y `DuenioResponse`) y con la interfaz del servicio.

## 3. Microservicios y responsabilidades

| Módulo | Puerto | Responsabilidad |
|---|---:|---|
| ms-dueno | 8081 | Gestión de dueños |
| ms-mascota | 8082 | Gestión de mascotas |
| ms-veterinario | 8083 | Gestión de veterinarios |
| ms-turno | 8084 | Gestión de turnos |
| ms-auth | 8085 | Registro, autenticación y generación de JWT |
| api-gateway | 8080 | Punto de entrada, enrutamiento y validación JWT |
| eureka-server | 8761 | Registro y descubrimiento de servicios |
| config-server | 8888 | Configuración centralizada |

## 4. Bases de datos

Cada microservicio administra su propia base de datos MySQL.

| Microservicio | Base de datos |
|---|---|
| ms-dueno | dueno_db |
| ms-mascota | mascota_db |
| ms-veterinario | veterinario_db |
| ms-turno | turno_db |
| ms-auth | patitas_auth |

Las relaciones entre microservicios se representan mediante identificadores (`Long`), evitando relaciones JPA directas entre bases de datos independientes.

## 5. Configuración centralizada

El proyecto utiliza Spring Cloud Config Server para obtener la configuración desde el repositorio Git:

**Repositorio:** https://github.com/Dantete-Lv/patitas-config

Archivos de configuración:

```text
patitas-config/
├── application.yml
├── api-gateway.yml
├── ms-auth.yml
├── ms-dueno.yml
├── ms-mascota.yml
├── ms-veterinario.yml
└── ms-turno.yml
```

Los archivos individuales contienen la configuración específica de cada servicio, mientras que `application.yml` contiene propiedades compartidas (Eureka y Actuator). En cada módulo, el `application.yml` local define el nombre, el puerto cuando corresponde y la importación del Config Server.

Las credenciales de MySQL se leen de variables de entorno:

- `DB_PASSWORD`: obligatoria (no tiene valor por defecto).
- `DB_USERNAME`: opcional (por defecto `root`).

La clave utilizada para firmar y validar los JWT se configura mediante la propiedad `jwt.secret`. Esta propiedad debe tener exactamente el mismo valor en `ms-auth.yml` y `api-gateway.yml`.

La clave debe tener al menos 32 bytes para utilizar HMAC-SHA256 (HS256). No debe publicarse en documentación ni compartirse en repositorios públicos.

## 6. Requisitos previos

Antes de ejecutar el proyecto se necesita:

- JDK 21.
- MySQL Server, con las cinco bases de datos creadas (`dueno_db`, `mascota_db`, `veterinario_db`, `turno_db` y `patitas_auth`).
- Git.
- Acceso a internet: el Config Server clona el repositorio `patitas-config` al arrancar.
- La variable de entorno `DB_PASSWORD` definida.

En PowerShell, para la sesión actual:

```powershell
$env:DB_PASSWORD = "tu_password"
```

Si se utiliza otro usuario de MySQL:

```powershell
$env:DB_USERNAME = "tu_usuario"
```

## 7. Instalación y ejecución

Clonar el repositorio:

```bash
git clone https://github.com/Dantete-Lv/Veterinaria-Dlv.git
cd "Veterinaria-Dlv/Clase 1- Introducción/vet-system/MicroServices/patitas-felices"
```

Compilar todos los módulos:

```powershell
.\mvnw.cmd clean package -DskipTests
```

### Orden de arranque

Para garantizar que los servicios puedan obtener su configuración y registrarse correctamente, se debe respetar el siguiente orden:

**1. Config Server**

```powershell
.\mvnw.cmd spring-boot:run -pl config-server
```

Puerto: `8888`

**2. Eureka Server**

```powershell
.\mvnw.cmd spring-boot:run -pl eureka-server
```

Puerto: `8761`

**3. ms-auth**

```powershell
.\mvnw.cmd spring-boot:run -pl ms-auth
```

Puerto: `8085`

**4. Microservicios de negocio** (en cualquier orden)

```powershell
.\mvnw.cmd spring-boot:run -pl ms-dueno
.\mvnw.cmd spring-boot:run -pl ms-mascota
.\mvnw.cmd spring-boot:run -pl ms-veterinario
.\mvnw.cmd spring-boot:run -pl ms-turno
```

Puertos: `8081` a `8084`.

**5. API Gateway**

```powershell
.\mvnw.cmd spring-boot:run -pl api-gateway
```

Puerto: `8080`

Cada servicio debe ejecutarse en su propio proceso o terminal.

El orden responde a las dependencias entre servicios: primero se obtiene la configuración centralizada, luego se inicia Eureka, después se registran los microservicios y finalmente se levanta Gateway.

Todo cliente externo debe ingresar por el gateway (`http://localhost:8080`) y no directamente por los puertos internos de los microservicios.

## 8. API Gateway

El gateway funciona como punto de entrada del sistema y enruta las peticiones a los microservicios a través de Eureka (`lb://`).

| Ruta externa | Microservicio destino |
|---|---|
| `/api/duenos/**` | ms-dueno |
| `/api/mascotas/**` | ms-mascota |
| `/api/veterinarios/**` | ms-veterinario |
| `/api/turnos/**` | ms-turno |
| `/auth/**` | ms-auth |

Además, tiene CORS configurado y dos filtros globales:

- **LoggingFilter:** registra cada petición, su método HTTP, ruta, código de respuesta y duración.
- **AuthenticationFilter:** intercepta las peticiones, valida el JWT y rechaza las solicitudes sin un token válido.

Las rutas `/auth/**` quedan excluidas de la validación JWT para permitir el registro y el inicio de sesión.

Las rutas activas se pueden consultar en:

```text
http://localhost:8080/actuator/gateway/routes
```

## 9. Autenticación y seguridad mediante JWT (Sprint 14)

Se incorporó el microservicio `ms-auth`, responsable del registro de usuarios, la autenticación y la generación de tokens JWT.

### Responsabilidades de ms-auth

- Registrar usuarios en la base de datos `patitas_auth`.
- Codificar las contraseñas mediante BCrypt.
- Autenticar usuarios mediante sus credenciales.
- Generar tokens JWT firmados con HMAC-SHA256 (HS256).

### Modelo de usuario

La entidad `Usuario` almacena:

| Campo | Descripción |
|---|---|
| id | Identificador del usuario |
| username | Nombre de usuario único |
| password | Contraseña codificada mediante BCrypt |
| rol | Rol asignado al usuario |

Los roles definidos son:

- `ADMIN`
- `VET`
- `RECEPCIONISTA`

### Endpoints de autenticación

Todas las peticiones se realizan a través del API Gateway.

**Registro de usuario**

```http
POST http://localhost:8080/auth/register
Content-Type: application/json
```

Body:

```json
{
  "username": "usuario",
  "password": "1234",
  "rol": "ADMIN"
}
```

Respuesta esperada: HTTP 200 con un objeto que contiene el token JWT.

**Inicio de sesión**

```http
POST http://localhost:8080/auth/login
Content-Type: application/json
```

Body:

```json
{
  "username": "usuario",
  "password": "1234"
}
```

Respuesta esperada: HTTP 200 con un objeto que contiene el token JWT.

### Estructura del JWT

El token generado contiene:

- `sub`: nombre de usuario.
- `rol`: rol del usuario.
- `iat`: fecha de emisión.
- `exp`: fecha de expiración.

La duración configurada del token es de 24 horas.

### Validación en API Gateway

El `AuthenticationFilter` implementa un filtro global mediante Spring Cloud Gateway (`GlobalFilter`).

El proceso de validación es el siguiente:

1. Obtiene la ruta de la petición.
2. Permite el paso de las rutas `/auth/**` sin exigir autenticación.
3. Obtiene el encabezado `Authorization`.
4. Comprueba que exista y tenga el formato `Bearer <token>`.
5. Extrae el token.
6. Valida su firma y expiración mediante `JwtService`.
7. Si es válido, extrae el username y agrega el encabezado `X-Auth-User`.
8. Si falta el token o no es válido, devuelve HTTP 401 Unauthorized.

Los microservicios de negocio no realizan la validación JWT individualmente: confían en las peticiones que llegan a través del API Gateway.

### Flujo de autenticación

```text
Cliente
   |
   | POST /auth/login
   v
API Gateway
   |
   v
ms-auth
   |
   | Verifica credenciales
   | Genera JWT
   v
Cliente recibe token
   |
   | GET /api/mascotas
   | Authorization: Bearer <token>
   v
API Gateway
   |
   | AuthenticationFilter
   | Valida JWT
   |
   +---- Token inválido ----> HTTP 401
   |
   | Token válido
   v
ms-mascota
   |
   v
Respuesta al cliente
```

## 10. Monitoreo y documentación de API

### Eureka Dashboard

Permite consultar los servicios registrados:

```text
http://localhost:8761
```

### Config Server

Permite consultar la configuración centralizada:

```text
http://localhost:8888/ms-auth/default
http://localhost:8888/api-gateway/default
http://localhost:8888/ms-dueno/default
http://localhost:8888/ms-mascota/default
http://localhost:8888/ms-veterinario/default
http://localhost:8888/ms-turno/default
```

### Spring Boot Actuator

Los microservicios exponen endpoints de monitoreo, según su configuración.

```text
http://localhost:8081/actuator/health
http://localhost:8081/actuator/info
http://localhost:8081/actuator/metrics
```

En `ms-dueno` también están habilitados `env`, `beans` y `mappings`. En `ms-turno` se exponen `circuitbreakers` y `circuitbreakerevents` (ver sección 12).

### Swagger / OpenAPI

Documentación interactiva de las API de negocio:

```text
http://localhost:8081/swagger-ui/index.html
http://localhost:8082/swagger-ui/index.html
http://localhost:8083/swagger-ui/index.html
http://localhost:8084/swagger-ui/index.html
```

## 11. Comunicación entre microservicios

El sistema utiliza Spring Cloud OpenFeign para realizar llamadas HTTP entre servicios.

El microservicio `ms-turno` consulta a `ms-mascota` y a `ms-veterinario` para validar que existan antes de registrar un turno. La resolución de servicios se realiza por nombre mediante Eureka, sin direcciones ni puertos fijos.

Dentro de `ms-turno` se respeta la arquitectura hexagonal: el dominio usa los puertos de salida `MascotaServicePort` y `VeterinarioServicePort`, que implementan los adaptadores `MascotaFeignAdapter` y `VeterinarioFeignAdapter`. Cada servicio define sus propios DTO de consumo, sin compartir clases de dominio.

Se configuraron timeouts (`connectTimeout: 3000` y `readTimeout: 5000`).

## 12. Tolerancia a fallos

El módulo `ms-turno` incorpora Resilience4j en los adaptadores de salida (Feign), con dos instancias, `mascotaService` y `veterinarioService`:

| Patrón | Configuración |
|---|---|
| Circuit Breaker | Ventana de 10 llamadas, mínimo 5, umbral de fallos 50%, 10 s en OPEN, 3 llamadas de prueba en HALF_OPEN |
| Retry | 3 intentos, espera de 1 s con backoff exponencial (multiplicador 2) |
| Fallback | Lanza `ServicioNoDisponibleException`, que el `GlobalExceptionHandler` convierte en HTTP 503 |

Estado de los circuitos y su historial:

```text
http://localhost:8084/actuator/health
http://localhost:8084/actuator/circuitbreakerevents/mascotaService
```

### Escenarios verificados

1. **Circuito CLOSED:** con todos los servicios arriba, los turnos se crean con normalidad.
2. **Circuito OPEN:** con `ms-mascota` apagado, las peticiones responden 503 con el mensaje de fallback y el circuito pasa a `OPEN`.
3. **Recuperación:** al levantar de nuevo `ms-mascota`, el circuito pasa por `HALF_OPEN` y vuelve a `CLOSED`.

## 13. Cómo probar el sistema

Todas las peticiones externas se realizan contra el API Gateway (`http://localhost:8080`).

### Operaciones de negocio

**Crear dueño**

```http
POST /api/duenos
```

```json
{
  "nombre": "Carlos",
  "apellido": "Ruiz",
  "dni": "12345678",
  "email": "carlos@mail.com",
  "telefono": "1122334455"
}
```

**Crear mascota**

```http
POST /api/mascotas
```

```json
{
  "nombre": "Luna",
  "especie": "Gato",
  "raza": "Siamés",
  "fechaNacimiento": "2023-01-10",
  "duenioId": 1
}
```

**Crear veterinario**

```http
POST /api/veterinarios
```

```json
{
  "nombre": "Marta",
  "apellido": "López",
  "matricula": "MP123",
  "especialidad": "Felinos",
  "email": "marta@patitas.com"
}
```

**Crear turno**

```http
POST /api/turnos
```

```json
{
  "fechaHora": "2026-11-25T10:00:00",
  "motivo": "Control anual",
  "mascotaId": 1,
  "veterinarioId": 1
}
```

Respuestas esperadas: `201` al crear; `404` si la mascota o el veterinario no existen; `409` si el email, DNI o matrícula ya existe; `503` si un servicio remoto no está disponible.

### Pruebas de autenticación JWT

Los siguientes escenarios se verificaron mediante Postman:

| Escenario | Petición | Resultado esperado |
|---|---|---|
| Registro | POST `/auth/register` | HTTP 200 + JWT |
| Login | POST `/auth/login` | HTTP 200 + JWT |
| Petición autenticada | GET `/api/mascotas` con Bearer Token válido | HTTP 200 |
| Petición sin token | GET `/api/mascotas` sin Authorization | HTTP 401 |
| Token inválido o expirado | GET `/api/mascotas` con JWT inválido | HTTP 401 |

Para realizar las peticiones protegidas, se debe configurar en Postman:

- Authorization: `Bearer Token`.
- Token: JWT obtenido mediante el endpoint de login.

## 14. Decisiones y diferencias respecto de los sprints

- **DNI en ms-dueno:** se agregó el campo `dni` (único y obligatorio) como extensión intencional del modelo del Sprint 9. Los demás campos coinciden con el enunciado (`id`, `nombre`, `apellido`, `email`, `telefono`).
- **Rate Limiter (Sprint 13, Paso 6):** no se activó en el gateway. El filtro `RequestRateLimiter`, tal como figura en el enunciado, requiere además un `KeyResolver` que el sprint no define, y con el filtro activo no se podían crear turnos a través del gateway. La dependencia de Redis (`spring-boot-starter-data-redis-reactive`) queda en el `pom.xml` del gateway.
- **Retry junto al Circuit Breaker:** como el enunciado indica `@CircuitBreaker` y `@Retry` con el mismo fallback, aun con el circuito abierto cada respuesta tarda unos 3 segundos (espera de 1 s y 2 s entre reintentos) antes de devolver el 503.
- **Compatibilidad con Spring Boot 4:** se usa `resilience4j-spring-boot4` y `spring-boot-starter-aspectj` (en lugar de `resilience4j-spring-boot3` y `spring-boot-starter-aop`), y las rutas del gateway van bajo `spring.cloud.gateway.server.webflux`.
- **Config Server con Git:** la configuración se lee del repositorio `patitas-config` en GitHub, como indica el Sprint 10.
- **Autenticación centralizada (Sprint 14):** se incorporó `ms-auth` para gestionar usuarios y generar JWT. El API Gateway valida los tokens mediante un filtro global antes de permitir el acceso a las rutas protegidas. Los microservicios de negocio no implementan validación JWT individual.

## 15. Estado del proyecto

Proyecto académico desarrollado incrementalmente mediante sprints.

La implementación incluye:

- Arquitectura hexagonal.
- Separación de responsabilidades en microservicios.
- Registro y descubrimiento de servicios mediante Eureka.
- Configuración centralizada mediante Spring Cloud Config.
- Comunicación entre microservicios con OpenFeign.
- API Gateway con enrutamiento y filtros globales.
- Tolerancia a fallos mediante Resilience4j.
- Registro y autenticación de usuarios mediante `ms-auth`.
- Generación y validación de tokens JWT mediante el API Gateway.

**El proyecto llega hasta el Sprint 14**, incluyendo la implementación y verificación del flujo de autenticación JWT.

---

**Universidad de Palermo — 2026**  
Microservicios y APIs Escalables  
Proyecto: Patitas Felices