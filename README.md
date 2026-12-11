# CoWorkHub

CoWorkHub es un sistema de gestión de reservas para una red de espacios de coworking. Administra las **sedes** y
sus **salas** (con equipamiento, capacidad y tarifa por hora), los **servicios adicionales** y los **planes de
membresía**, y permite que los **miembros** reserven salas aplicando las reglas del negocio: sin traslapes, dentro
del horario de la sede, con límites por plan, costos según las horas incluidas del plan y cargos por cancelación
tardía.

Incluye:

- Una **API REST** con Spring Boot, documentada con OpenAPI/Swagger.
- **Seguridad con JWT** y tres roles (ADMIN, RECEPTIONIST, MEMBER).
- Persistencia en **MySQL**.
- Un **frontend web** en HTML, CSS y JavaScript que se sirve desde la misma aplicación.

## Inicio rápido

Para probar el proyecto en pocos minutos (solo necesitas Git, Docker y JDK 21):

1. **Clona el repositorio:**

   ```bash
   git clone https://github.com/ledre1018-hue/Coworkhub-Leonel.git
   cd Coworkhub-Leonel
   ```

2. **Levanta MySQL con Docker** (puerto 3309; base, usuario y contraseña `coworkhub`):

   ```bash
   docker run -d --name coworkhub-mysql \
     -p 3309:3306 \
     -e MYSQL_DATABASE=coworkhub \
     -e MYSQL_USER=coworkhub \
     -e MYSQL_PASSWORD=coworkhub \
     -e MYSQL_ROOT_PASSWORD=cambia-esta-clave \
     mysql:8.4
   ```

   Espera unos segundos a que MySQL termine de iniciar antes del paso 4.

3. **Ten JDK 21.** Comprueba la versión con `java -version`. Si en el `PATH` hay otra versión, apunta `JAVA_HOME`
   al JDK 21:

   ```bash
   export JAVA_HOME=$HOME/jdk-21; export PATH=$JAVA_HOME/bin:$PATH
   ```

4. **Arranca la aplicación** (la primera vez Maven descarga las dependencias):

   ```bash
   ./mvnw spring-boot:run
   ```

5. **Abre en el navegador:**
   - Frontend: **http://localhost:8080/**
   - Swagger UI: **http://localhost:8080/doc/swagger-ui.html**

**No hay que crear tablas ni cargar datos a mano.** En cada arranque, Hibernate crea el esquema a partir de las
entidades (`spring.jpa.hibernate.ddl-auto=create`) y ejecuta `src/main/resources/import.sql` con los datos de
prueba. Por eso cada reinicio deja la base en su estado inicial.

## Usuarios de prueba

> **Usa estas credenciales para entrar.** Las carga `import.sql`, con las contraseñas cifradas con BCrypt.

| Usuario | Contraseña | Rol |
|---|---|---|
| `leonel` | `leo1018` | ADMIN |
| `recepcion` | `recep123` | RECEPTIONIST |
| `ana` | `ana123` | MEMBER (Ana Gómez) |
| `luis` | `luis123` | MEMBER (Luis Pérez) |

- **En el frontend:** abre http://localhost:8080/, escribe el usuario y la contraseña en el formulario y pulsa
  **Ingresar**. La aplicación muestra solo las secciones del rol de ese usuario.
- **En Swagger:** ejecuta `POST /auth/login` con `{"username": "leonel", "password": "leo1018"}` (u otro usuario),
  copia el `token` de la respuesta, pulsa el botón **Authorize** y pega el token. Desde ahí, todas las peticiones
  de Swagger lo envían como `Authorization: Bearer <token>`.

## Ver la base de datos (opcional)

Para mirar las tablas con DBeaver, MySQL Workbench o cualquier cliente MySQL, usa estos datos de conexión:

| Dato | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `3309` |
| Base de datos | `coworkhub` |
| Usuario | `coworkhub` |
| Contraseña | `coworkhub` |

- **Error "Public Key Retrieval is not allowed" en DBeaver:** pon la propiedad del driver
  `allowPublicKeyRetrieval=true`.
- **Tablas:** `locations`, `rooms`, `equipment`, `room_equipment`, `additional_services`, `membership_plans`,
  `user_accounts`, `members`, `bookings` y `booking_items`. El modelo completo está en
  [`docs/03-modelo-er.md`](docs/03-modelo-er.md).
- **Ciclo de los datos:** el esquema y los datos se recrean en cada arranque de la aplicación.

## Problemas frecuentes

| Problema | Síntoma | Solución |
|---|---|---|
| **El puerto 8080 está ocupado** | La app no arranca: `java.net.BindException` con *"Address already in use"* (en español, *"La dirección ya se está usando"*) | Usa otro puerto con `SERVER_PORT=8082 ./mvnw spring-boot:run` y abre http://localhost:8082/ y http://localhost:8082/doc/swagger-ui.html |
| **MySQL está apagado** | La app falla al arrancar con un error de conexión JDBC (*"Communications link failure"*) | Enciende el contenedor con `docker start coworkhub-mysql` (comprueba con `docker ps`) y vuelve a arrancar la app |
| **Versión de Java incorrecta** | `./mvnw` falla al compilar (por ejemplo, *"release version 21 not supported"*) | El proyecto necesita **JDK 21**: instálalo y ejecuta `export JAVA_HOME=<ruta del JDK 21>; export PATH=$JAVA_HOME/bin:$PATH` |
| **El puerto 3309 está ocupado** | `docker run` falla con *"port is already allocated"* | Publica MySQL en otro puerto (por ejemplo `-p 3310:3306` en el `docker run`) y arranca la app con `DB_URL='jdbc:mysql://localhost:3310/coworkhub?connectionTimeZone=LOCAL&forceConnectionTimeZoneToSession=true'` |
| **Ya existe el contenedor `coworkhub-mysql`** | `docker run` dice que el nombre ya está en uso | No lo crees otra vez: enciéndelo con `docker start coworkhub-mysql` |

## Integrantes

Proyecto individual.

| Nombre | GitHub |
|---|---|
| Leonel | [ledre1018-hue](https://github.com/ledre1018-hue) |

## Tecnologías y versiones

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje |
| Spring Boot | 4.1.3 (Spring Framework 7, Spring Security 7) | Web MVC, Data JPA, Validation, Security, Actuator |
| Hibernate | 7 (incluido en Spring Boot) | ORM, generación del esquema y carga de `import.sql` |
| Maven | Maven Wrapper (`./mvnw`) | Construcción y pruebas |
| MySQL | 8.4 | Base de datos (driver `mysql-connector-j`) |
| springdoc-openapi | 3.1.1 | Documentación OpenAPI 3 y Swagger UI |
| Nimbus JOSE + JWT | 10.9.1 | Emisión y validación de tokens JWT (HS256) |
| BCrypt | spring-security-crypto | Cifrado de contraseñas |
| Frontend | HTML5, CSS3 y JavaScript (ES2020) | Interfaz web sin frameworks ni dependencias externas |
| JUnit 5 + MockMvc | Incluidos en `spring-boot-starter-test` | Pruebas de integración |

## Prerrequisitos

- **JDK 21.** Con otra versión de Java en el `PATH`, apunta `JAVA_HOME` al JDK 21, por ejemplo
  `export JAVA_HOME=$HOME/jdk-21; export PATH=$JAVA_HOME/bin:$PATH`.
- **Maven:** no hace falta instalarlo, el proyecto trae el wrapper `./mvnw`.
- **MySQL 8:** con **Docker** (recomendado) o instalado en el equipo.
- Opcional: `curl` y `bash` para `docs/escenarios.sh`, y Postman o Insomnia para la colección.

## Variables de entorno

Todas tienen un valor por defecto para desarrollo (en `src/main/resources/application.properties`).

| Variable | Por defecto | Descripción |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3309/coworkhub?connectionTimeZone=LOCAL&forceConnectionTimeZoneToSession=true` | URL JDBC de MySQL |
| `DB_USER` | `coworkhub` | Usuario de la base de datos |
| `DB_PASSWORD` | `coworkhub` | Contraseña de la base de datos (solo desarrollo) |
| `JWT_SECRET` | valor de desarrollo incluido en `application.properties` | Secreto HS256 para firmar los tokens. **Obligatorio fuera de desarrollo**: mínimo 32 caracteres, si no la app no arranca. |
| `SERVER_PORT` | `8080` | Puerto HTTP de la aplicación |

Otras propiedades (en `application.properties`): `coworkhub.jwt.expiration-minutes=60` y
`coworkhub.min-advance-hours=1` (anticipación mínima de una reserva).

## Preparación de MySQL

### Opción A: Docker

```bash
docker run -d --name coworkhub-mysql \
  -p 3309:3306 \
  -e MYSQL_DATABASE=coworkhub \
  -e MYSQL_USER=coworkhub \
  -e MYSQL_PASSWORD=coworkhub \
  -e MYSQL_ROOT_PASSWORD=cambia-esta-clave \
  mysql:8.4
```

Después: `docker start coworkhub-mysql` para encenderlo y `docker stop coworkhub-mysql` para apagarlo. El
contenedor expone MySQL en el puerto **3309** del equipo, que es el que usa `DB_URL` por defecto.

### Opción B: MySQL instalado

Como usuario administrador de MySQL:

```sql
CREATE DATABASE coworkhub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'coworkhub'@'localhost' IDENTIFIED BY 'coworkhub';
GRANT ALL PRIVILEGES ON coworkhub.* TO 'coworkhub'@'localhost';
FLUSH PRIVILEGES;
```

Si MySQL escucha en el puerto 3306 (el habitual), indica la URL al arrancar:

```bash
export DB_URL='jdbc:mysql://localhost:3306/coworkhub?connectionTimeZone=LOCAL&forceConnectionTimeZoneToSession=true'
```

No hay que crear tablas a mano. Con `spring.jpa.hibernate.ddl-auto=create`, Hibernate **crea el esquema en cada
arranque** a partir de las entidades JPA y luego ejecuta `src/main/resources/import.sql`, que carga los datos de
prueba. Por eso los datos vuelven a su estado inicial cada vez que se reinicia la aplicación.

> **`import.sql` y `migration.sql`:** Hibernate solo ejecuta `import.sql`.
> `src/main/resources/migration.sql` es una **copia con el mismo contenido**, la copia de referencia del script de
> datos que pide el entregable. Si cambias los datos, actualiza los dos archivos.

## Ejecución

### Backend

```bash
./mvnw spring-boot:run                     # puerto 8080
SERVER_PORT=8082 ./mvnw spring-boot:run    # otro puerto
```

Para comprobar que arrancó: `curl http://localhost:8080/actuator/health` debe responder `{"status":"UP"}`.

También se puede empaquetar y ejecutar el jar:

```bash
./mvnw clean package
java -jar target/coworkhub-0.0.1-SNAPSHOT.jar
```

### Frontend

El frontend está en `src/main/resources/static` y lo sirve la misma aplicación: mismo origen, sin CORS y sin pasos
de construcción. Con el backend en marcha, abre:

- **http://localhost:8080/**, o el puerto que hayas configurado; por ejemplo http://localhost:8082/ con
  `SERVER_PORT=8082`.

El login guarda el token en `sessionStorage` y la aplicación (`app.html`) muestra solo las secciones del rol del
usuario. Los usuarios están en [Usuarios de prueba](#usuarios-de-prueba).

## Roles y permisos (RN-13)

| Operación | ADMIN | RECEPTIONIST | MEMBER |
|---|:-:|:-:|:-:|
| Consultar catálogos (sedes, salas, equipamientos, servicios, planes) | ✅ | ✅ | ✅ |
| Crear, editar o eliminar catálogos | ✅ | ❌ | ❌ |
| Listar, registrar, editar, suspender/activar y eliminar miembros | ✅ | ✅ | ❌ |
| Ver un miembro y su consumo mensual | ✅ | ✅ | Solo el suyo |
| Consultar disponibilidad | ✅ | ✅ | ✅ |
| Crear una reserva | ✅ (para cualquier miembro) | ✅ (para cualquier miembro) | Solo con su `miembroId` |
| Ver una reserva, agregar o quitar servicios, cancelar | ✅ | ✅ | Solo las suyas |
| Listar reservas por `?miembroId=` | ✅ | ✅ | Solo el suyo |
| Listar por `?salaId=&fecha=` o `?estado=` | ✅ | ✅ | ❌ |
| Confirmar y completar reservas | ✅ | ✅ | ❌ |

- **Sin token**, o con un token vencido o alterado: `401` con código `NO_AUTENTICADO`.
- **Sin permiso:** `403` con código `ACCESO_DENEGADO`.
- **Recurso que no existe:** sigue respondiendo `404`.

En el frontend:

- **ADMIN** ve Catálogos (con alta, edición y baja), Miembros, Reservas y Disponibilidad.
- **RECEPTIONIST** ve Miembros, Reservas, Disponibilidad y Catálogos en solo lectura.
- **MEMBER** ve Disponibilidad (con botón "Reservar"), Mis reservas, Mi consumo y Catálogos en solo lectura.

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/login` | Inicia sesión: `{username, password}` → `{token, tipo: "Bearer", expiraEn: 3600}` (público) |
| GET | `/auth/perfil` | Usuario, rol y `miembroId` del token |
| GET, POST | `/api/sedes` | Listar y crear sedes |
| GET, PUT, DELETE | `/api/sedes/{id}` | Obtener, actualizar y eliminar una sede |
| GET, POST | `/api/salas` (`?sedeId=`) | Listar (opcionalmente por sede) y crear salas con `equipamientoIds` |
| GET, PUT, DELETE | `/api/salas/{id}` | Obtener, actualizar y eliminar una sala |
| GET, POST, PUT, DELETE | `/api/equipamientos[/{id}]` | CRUD de equipamientos |
| GET, POST, PUT, DELETE | `/api/servicios-adicionales[/{id}]` | CRUD de servicios adicionales |
| GET, POST, PUT, DELETE | `/api/planes[/{id}]` | CRUD de planes |
| GET, POST | `/api/miembros` (`?nombre=&estado=`) | Listar con filtros y registrar un miembro (con su cuenta) |
| GET, PUT, DELETE | `/api/miembros/{id}` | Obtener, actualizar y eliminar un miembro |
| PATCH | `/api/miembros/{id}/suspender`, `/api/miembros/{id}/activar` | Cambiar el estado del miembro |
| GET | `/api/miembros/{id}/consumo?mes=yyyy-MM` | Consumo mensual |
| GET | `/api/disponibilidad?sedeId=&fecha=&horaInicio=&horaFin=` (`&capacidadMinima=&equipamientoIds=`) | Salas libres |
| POST | `/api/reservas` | Crear una reserva (`PENDING`) con servicios opcionales |
| GET | `/api/reservas?miembroId=` \| `?salaId=&fecha=` \| `?estado=` | Listar reservas (exactamente un filtro) |
| GET | `/api/reservas/{id}` | Detalle con costos y servicios |
| POST, DELETE | `/api/reservas/{id}/servicios`, `/api/reservas/{id}/servicios/{servicioId}` | Agregar o quitar un servicio (solo `PENDING`) |
| POST | `/api/reservas/{id}/confirmar`, `/completar`, `/cancelar` | Cambiar el estado de la reserva |
| GET | `/actuator/health` | Estado de la aplicación (público) |

Todos los errores usan el mismo cuerpo: `{"error": "mensaje", "codigo": "RN-01", "timestamp": "2030-06-03T13:00:00Z"}`.

## Documentación de la API (Swagger)

- **Swagger UI:** http://localhost:8080/doc/swagger-ui.html. El puerto sigue a `SERVER_PORT`; por ejemplo,
  http://localhost:8082/doc/swagger-ui.html. Es pública: para probar los endpoints, haz login en
  `POST /auth/login` y pega el token en el botón **Authorize**.
- **OpenAPI en JSON:** http://localhost:8080/v3/api-docs, con grupos en `/v3/api-docs/{grupo}`: `autenticacion`,
  `catalogos`, `miembros`, `disponibilidad` y `reservas`.
- **Copia exportada:** [`docs/openapi.json`](docs/openapi.json).

## Pruebas

### Pruebas automatizadas (JUnit)

```bash
./mvnw clean verify
```

Necesitan MySQL en marcha, porque las pruebas de integración usan la misma base. Resultado actual: **55 pruebas,
0 fallos** (`BUILD SUCCESS`).

| Clase | Pruebas | Qué cubre |
|---|---:|---|
| `CoworkhubApplicationTests` | 2 | Contexto, beans y BCrypt |
| `persistence/ImportSqlDataTest` | 3 | Datos de `import.sql` y contraseñas BCrypt |
| `persistence/PersistenceConstraintsTest` | 2 | Restricciones únicas y la consulta de traslape |
| `presentation/CatalogoYMiembrosApiTest` | 8 | Catálogos, miembros, validaciones, RN-11, RN-12 y escenarios 12 y 14 |
| `presentation/ReservasEscenariosTest` | 10 | Escenarios 2, 3, 5, 6, 7, 8 y 11, disponibilidad y filtros |
| `presentation/ReservasRelojFijoTest` | 4 | Escenarios 1 y 4, horas incluidas y exceso, precio aplicado (`Clock` fijo) |
| `presentation/ReservasValidacionesTest` | 5 | RN-03 (anticipación mínima), RN-04 (sala inactiva y capacidad), RN-05 (miembro suspendido) y RN-06 (máximo de reservas del plan) |
| `presentation/ReservaConcurrenciaTest` | 1 | Escenario 13 con dos hilos simultáneos |
| `presentation/SeguridadTest` | 14 | Login, perfil, escenarios 9 y 10 y permisos por rol y por dueño |
| `presentation/OpenApiDocsTest` | 3 | Swagger UI y grupos de OpenAPI |
| `presentation/FrontendEstaticoTest` | 3 | El frontend es público y la API sigue protegida |

### Script de escenarios de aceptación

Con la aplicación en marcha:

```bash
SERVER_PORT=8082 docs/escenarios.sh
```

El script ejecuta los **14 escenarios de aceptación** contra la API con `curl`:

- Hace login con los cuatro usuarios y calcula las fechas relativas a la hora actual, dentro del horario de la
  sede.
- Lanza en paralelo las dos peticiones del escenario 13 (`&` y `wait`).
- Imprime una línea `PASS`/`FAIL` por escenario con el código HTTP y el `codigo` de error obtenidos, y un resumen
  al final. Termina con código de salida distinto de 0 si algo falla.
- Solo necesita bash, curl y GNU date.
- Se puede repetir: cancela lo que crea y elige salas libres con `/api/disponibilidad`.

La última ejecución está guardada en [`docs/evidencia-escenarios.txt`](docs/evidencia-escenarios.txt).

### Colección de Postman / Insomnia

- [`docs/coworkhub.postman_collection.json`](docs/coworkhub.postman_collection.json): formato Postman v2.1,
  importable también en Insomnia.
- [`docs/coworkhub.postman_environment.json`](docs/coworkhub.postman_environment.json): environment con
  `baseUrl = http://localhost:8082` y las variables de los tokens.

Orden de ejecución:

1. **Autenticación:** los cuatro logins guardan su token en el environment.
2. **Escenarios:** los 14 escenarios, con tests de código HTTP y `codigo` de error.
3. **Ejemplos por recurso:** catálogos, miembros, disponibilidad, consumo y el ciclo de estados de una reserva.
4. **Limpieza.**

Los escenarios 5, 6 y 7 usan las reservas 1, 2 y 3 de `import.sql`, que dependen de la hora de arranque. Ejecuta
la colección una vez por arranque de la aplicación, dentro de las 3 horas siguientes.

## Estructura del proyecto

```
Coworkhub-Leonel/
├── pom.xml, mvnw, .mvn/                 Maven y su wrapper
├── docs/                                Entregables: análisis, OpenAPI, Postman, script y evidencia
└── src/
    ├── main/
    │   ├── java/com/coworkhub/
    │   │   ├── CoworkhubApplication.java
    │   │   ├── config/                  Clock, PasswordEncoder, ConfiguracionNegocio, OpenApiConfig
    │   │   │   └── security/            SecurityConfig, JwtService, filtro JWT, Permisos, ControlAcceso, 401/403
    │   │   ├── presentation/            Capa web
    │   │   │   ├── controller/          Controladores REST (auth, catálogos, miembros, disponibilidad, reservas)
    │   │   │   ├── dto/                 Records de petición y respuesta (y ErrorResponse)
    │   │   │   ├── exception/           GlobalExceptionHandler: cuerpo de error único
    │   │   │   └── doc/                 Textos y ejemplos para OpenAPI
    │   │   ├── business/                Capa de negocio
    │   │   │   ├── service/             Interfaces e implementaciones (reglas RN-01 a RN-12)
    │   │   │   ├── costo/               Cálculo del costo de sala (estrategias @Primary/@Qualifier)
    │   │   │   └── exception/           ReglaNegocioException, RecursoNoEncontrado, SolicitudInvalida
    │   │   └── persistence/             Capa de datos
    │   │       ├── entity/              Entidades JPA y enums
    │   │       └── repository/          Repositorios Spring Data JPA
    │   └── resources/
    │       ├── application.properties
    │       ├── import.sql               Datos de prueba (lo ejecuta Hibernate)
    │       ├── migration.sql            Copia de referencia de import.sql
    │       └── static/                  Frontend: index.html, app.html, css/, js/
    └── test/java/com/coworkhub/         Pruebas JUnit (persistence/ y presentation/)
```

El flujo es **presentation → business → persistence**: los controladores solo traducen HTTP ↔ DTO, los servicios
aplican las reglas y los repositorios acceden a la base. La seguridad (`config/security`) actúa antes de los
controladores, con un filtro JWT y `@PreAuthorize`.

## Reglas de negocio implementadas

| Regla | Resumen | Error |
|---|---|---|
| RN-01 | Sin traslapes de reservas `PENDING`/`CONFIRMED` en la misma sala (las contiguas sí se permiten) | `409 RN-01` |
| RN-02 | Duración de 30 min a 8 h, en múltiplos de 30 min, el mismo día | `409 RN-02` |
| RN-03 | Dentro del horario de la sede y con al menos 1 h de anticipación | `409 RN-03` |
| RN-04 | La sala debe estar activa y con capacidad para los asistentes | `409 RN-04` |
| RN-05 | Solo los miembros `ACTIVE` pueden reservar | `409 RN-05` |
| RN-06 | Máximo de reservas activas futuras según el plan | `409 RN-06` |
| RN-07 | Costo de sala = horas en exceso × tarifa × (1 − descuento/100); total = sala + servicios | — |
| RN-08 | Cancelar con 24 h o más: cargo 0; entre 2 h y 24 h: 50 % del costo de sala; con menos de 2 h: no se permite | `409 RN-08` |
| RN-09 | Transiciones PENDING→CONFIRMED→COMPLETED y PENDING/CONFIRMED→CANCELLED | `409 RN-09` |
| RN-10 | Los servicios solo se cambian con la reserva en `PENDING` | `409 RN-10` |
| RN-11 | Nombres, documentos, emails y usuarios únicos (nombre de sala único por sede) | `409 RN-11` |
| RN-12 | No se elimina lo que está en uso (sede con salas, sala con reservas, etc.) | `409 RN-12` |
| RN-13 | Permisos por rol y por dueño de la reserva o del miembro | `401 NO_AUTENTICADO` / `403 ACCESO_DENEGADO` |

Las validaciones de formato responden `400 VALIDACION`, y los recursos que no existen, `404 NO_ENCONTRADO`. El
detalle de cada regla, con su clase y su prueba, está en
[`docs/04-trazabilidad.md`](docs/04-trazabilidad.md).

## Evidencia de funcionamiento

Salida de `docs/escenarios.sh` contra la aplicación recién arrancada (guardada en
[`docs/evidencia-escenarios.txt`](docs/evidencia-escenarios.txt)):

```text
CoWorkHub - escenarios de aceptacion
API: http://localhost:8082    Fecha y hora local: 2026-12-10 20:00:50 -05

Login correcto: leonel (ADMIN), recepcion (RECEPTIONIST), ana y luis (MEMBER)

PASS  Escenario 1  - Reservar sala con 2 servicios                              HTTP 201, codigo -; sala 100000.00 + servicios 10500.00 = total 110500.00 (esperado 201)
PASS  Escenario 2  - Traslape con otra reserva de la sala                       HTTP 409, codigo RN-01 (esperado 409 RN-01; base: reserva 4 de import.sql 09:00:00-10:00:00 del 2026-12-11)
PASS  Escenario 3  - Reserva contigua (empieza cuando termina la otra)          HTTP 201, codigo - (esperado 201; 10:00:00-11:00:00 del 2026-12-11)
PASS  Escenario 4  - Duracion de 45 min / fuera del horario de la sede          45 min: HTTP 409, codigo RN-02 (esperado 409 RN-02); 06:00-07:00: HTTP 409, codigo RN-03 (esperado 409 RN-03)
PASS  Escenario 5  - Cancelar con mas de 24 h (inicio en ~30 h)                 HTTP 200, codigo -; cargoCancelacion 0.00 (esperado 200 con cargo 0; inicio 2026-12-12T07:00:00)
PASS  Escenario 6  - Cancelar con 5 h (menos de 24 h): cargo del 50 %           HTTP 200, codigo -; costoSala 50000.00, cargoCancelacion 25000.00 (esperado 200 con 25000.00; faltaban ~10 h)
PASS  Escenario 7  - Cancelar con menos de 2 h                                  HTTP 409, codigo RN-08 (esperado 409 RN-08; reserva 3 de import.sql (la sede esta cerrada en la proxima hora))
PASS  Escenario 8  - Confirmar una reserva CANCELLED (reserva 14)               HTTP 409, codigo RN-09 (esperado 409 RN-09)
PASS  Escenario 9  - Ana (MEMBER) pide la reserva 2 de Luis                     HTTP 403, codigo ACCESO_DENEGADO (esperado 403 ACCESO_DENEGADO)
PASS  Escenario 10 - Sin token / con token alterado                             sin token: HTTP 401, codigo NO_AUTENTICADO; alterado: HTTP 401, codigo NO_AUTENTICADO (esperado 401 NO_AUTENTICADO)
PASS  Escenario 11 - Eliminar la Sala Andes (tiene reservas futuras)            HTTP 409, codigo RN-12 (esperado 409 RN-12)
PASS  Escenario 12 - Crear una sede sin nombre                                  HTTP 400, codigo VALIDACION (esperado 400 VALIDACION)
PASS  Escenario 13 - Dos solicitudes simultaneas a la misma sala y hora         A: HTTP 409, codigo RN-01; B: HTTP 201, codigo - (esperado un 201 y un 409 RN-01)
PASS  Escenario 14 - Listar miembros ?estado=SUSPENDED                          HTTP 200, codigo -; 1 miembro(s), 1 SUSPENDED (esperado 200 solo suspendidos)

Resumen: 14/14 PASS, 0 FAIL
```

Resultado de `./mvnw clean verify`: **Tests run: 55, Failures: 0, Errors: 0, Skipped: 0 → BUILD SUCCESS**.

Otras comprobaciones:

- Los 71 requests de la colección de Postman se ejecutaron en orden contra la API y dieron el código esperado.
- `docs/openapi.json` coincide con `/v3/api-docs` de la aplicación en marcha.
- La aplicación arranca bien con `import.sql` y `migration.sql` en `src/main/resources`.

## Decisiones de diseño

- **Concurrencia con lock pesimista.** `ReservaServiceImpl.crear` empieza bloqueando la fila de la sala
  (`RoomRepository.findByIdForUpdate`, `PESSIMISTIC_WRITE` → `SELECT … FOR UPDATE`) en una transacción
  `READ_COMMITTED`. Si llegan dos solicitudes a la misma sala, la segunda espera y, cuando obtiene el lock, la
  consulta de traslape ya ve la reserva de la primera y responde `409 RN-01` (escenario 13). Se bloquea solo esa
  sala, sin afectar las reservas de otras.
- **`@Primary` / `@Qualifier` para el cálculo de costos.** `CalculadoraCostoSala` tiene dos implementaciones:
  `CalculadoraTarifaPlena` (`@Qualifier("tarifaPlena")`, horas × tarifa) y `CalculadoraCostoConPlan`
  (`@Primary`), que aplica las horas incluidas y el descuento del plan y delega en la tarifa plena. Los servicios
  reciben la `@Primary` sin indicar cuál.
- **`Clock` inyectado.** Toda la lógica que depende de la hora (anticipación mínima, cancelaciones, reservas
  activas, expiración del JWT) usa un bean `Clock`, nunca `LocalDateTime.now()` directo. Así las pruebas usan un
  reloj fijo (`ReservasRelojFijoTest`) o un reloj desplazado (token vencido en `SeguridadTest`).
- **`BigDecimal` para el dinero.** Tarifas, precios, costos, descuentos y cargos son `BigDecimal` con escala 2 y
  redondeo `HALF_UP` (columnas `DECIMAL(12,2)` y `DECIMAL(5,2)`), para evitar los errores de redondeo de
  `double`.
- **Un solo cuerpo de error.** `GlobalExceptionHandler` y los manejadores de seguridad (`AuthenticationEntryPoint`
  y `AccessDeniedHandler`) devuelven siempre `{error, codigo, timestamp}`.
- **Seguridad sin sesión.** JWT HS256 de 60 minutos con `sub`, `rol` y `miembroId`; secreto en `JWT_SECRET`;
  `@PreAuthorize` con las expresiones de `Permisos` y la comprobación del dueño centralizada en `ControlAcceso`.
- **DTO como `record`** y entidades que nunca salen de la capa de negocio.
- **Frontend sin dependencias.** El texto que llega de la API se inserta siempre con `textContent` (nunca
  `innerHTML`) para evitar XSS.

## Documentos de análisis

| Documento | Contenido |
|---|---|
| [`docs/01-actores-y-casos-de-uso.md`](docs/01-actores-y-casos-de-uso.md) | Actores, casos de uso por rol y diagrama de casos de uso (Mermaid) |
| [`docs/02-glosario.md`](docs/02-glosario.md) | Términos del dominio |
| [`docs/03-modelo-er.md`](docs/03-modelo-er.md) | Modelo entidad-relación (Mermaid `erDiagram`) con tablas, claves, cardinalidades y enums |
| [`docs/04-trazabilidad.md`](docs/04-trazabilidad.md) | RF y RN ↔ endpoint ↔ clase ↔ prueba |
| [`docs/05-supuestos-y-alcance.md`](docs/05-supuestos-y-alcance.md) | Supuestos tomados y qué queda fuera del alcance |
| [`docs/openapi.json`](docs/openapi.json) | Especificación OpenAPI exportada |
| [`docs/escenarios.sh`](docs/escenarios.sh) y [`docs/evidencia-escenarios.txt`](docs/evidencia-escenarios.txt) | Script de los 14 escenarios y su última salida |
| [`docs/coworkhub.postman_collection.json`](docs/coworkhub.postman_collection.json) y [`docs/coworkhub.postman_environment.json`](docs/coworkhub.postman_environment.json) | Colección de Postman/Insomnia y su environment |
