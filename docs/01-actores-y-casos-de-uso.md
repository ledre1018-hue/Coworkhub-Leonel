# 01 · Actores y casos de uso

Este documento describe quién usa CoWorkHub y qué puede hacer cada uno, según lo que hay implementado en el
código: los permisos están en `config/security/Permisos.java` y `ControlAcceso.java` (RN-13), y las reglas en la
capa `business/service`.

## Actores

| Actor | Rol en el sistema | Descripción |
|---|---|---|
| Administrador | `ADMIN` | Gestiona los catálogos (sedes, salas, equipamientos, servicios adicionales, planes) y tiene acceso total a miembros y reservas. |
| Recepcionista | `RECEPTIONIST` | Atiende a los miembros: los registra, edita, suspende o activa, y gestiona reservas de cualquier miembro (crear, confirmar, completar, cancelar, servicios). Ve los catálogos en solo lectura. |
| Miembro | `MEMBER` | Persona con plan de membresía y cuenta de usuario. Consulta disponibilidad, reserva para sí mismo, gestiona sus propias reservas y consulta su consumo mensual. Ve los catálogos en solo lectura. |
| Sistema | — | La propia aplicación: valida el token JWT en cada petición, aplica las reglas de negocio (traslapes, horarios, límites del plan), calcula costos y cargos con el reloj (`Clock`) inyectado, y serializa las reservas simultáneas con un bloqueo pesimista. |

Todos los actores humanos se autentican con usuario y contraseña (`POST /auth/login`) y reciben un token JWT de 60
minutos que envían como `Authorization: Bearer <token>`.

## Casos de uso por actor

### Comunes a todos los roles

| ID | Caso de uso | Precondición | Flujo principal | Resultado |
|---|---|---|---|---|
| CU-01 | Iniciar sesión | Tener una cuenta (usuario y contraseña) | 1. Envía usuario y contraseña a `POST /auth/login`. 2. El sistema verifica la contraseña con BCrypt. 3. Emite un JWT HS256 con `sub`, `rol` y `miembroId`. | `200` con `{token, tipo: "Bearer", expiraEn: 3600}`; credenciales inválidas: `401 NO_AUTENTICADO`. |
| CU-02 | Consultar su perfil | Token válido | `GET /auth/perfil` | `200` con `{usuario, rol, miembroId}`. |
| CU-03 | Consultar catálogos | Token válido | `GET /api/sedes`, `/api/salas[?sedeId=]`, `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes` (y `/{id}`) | Listas o detalle; `404 NO_ENCONTRADO` si el id no existe. |
| CU-04 | Buscar disponibilidad | Token válido | `GET /api/disponibilidad?sedeId=&fecha=&horaInicio=&horaFin=` con `capacidadMinima` y `equipamientoIds` opcionales | Salas activas de la sede, sin reservas PENDING/CONFIRMED que se crucen, con la capacidad y todo el equipamiento pedido. |
| CU-05 | Cerrar sesión (frontend) | Sesión abierta en el navegador | Botón "Cerrar sesión" | Se borra el token de `sessionStorage` y se vuelve al login. |

### Administrador (`ADMIN`)

| ID | Caso de uso | Precondición | Flujo principal | Resultado |
|---|---|---|---|---|
| CU-10 | Gestionar sedes | Rol ADMIN | Crear (`POST /api/sedes`), editar (`PUT`) o eliminar (`DELETE /api/sedes/{id}`) | `201`/`200`; eliminar una sede con salas: `409 RN-12`; datos inválidos: `400 VALIDACION`. |
| CU-11 | Gestionar salas | Rol ADMIN, la sede existe | Crear o editar con nombre, tipo, capacidad, tarifa por hora, activa, sede y `equipamientoIds`; eliminar | Nombre repetido en la misma sede: `409 RN-11`; eliminar una sala con reservas: `409 RN-12`. |
| CU-12 | Gestionar equipamientos | Rol ADMIN | Crear, editar, eliminar | Nombre repetido: `409 RN-11`; eliminar uno asignado a salas: `409 RN-12`. |
| CU-13 | Gestionar servicios adicionales | Rol ADMIN | Crear, editar (nombre, precio unitario), eliminar | Nombre repetido: `409 RN-11`; eliminar uno usado en reservas: `409 RN-12`. Cambiar el precio no altera las reservas existentes (guardan el precio aplicado). |
| CU-14 | Gestionar planes | Rol ADMIN | Crear, editar (horas incluidas, descuento en exceso, máximo de reservas activas), eliminar | Nombre repetido: `409 RN-11`; eliminar un plan con miembros: `409 RN-12`. |
| CU-15 | Todo lo del recepcionista | Rol ADMIN | Ver CU-20 a CU-27 | Igual que el recepcionista. |

### Recepcionista (`RECEPTIONIST`) y Administrador

| ID | Caso de uso | Precondición | Flujo principal | Resultado |
|---|---|---|---|---|
| CU-20 | Listar y filtrar miembros | Rol ADMIN o RECEPTIONIST | `GET /api/miembros[?nombre=][&estado=ACTIVE\|SUSPENDED]` | Lista filtrada (escenario 14). |
| CU-21 | Registrar miembro | El plan existe | `POST /api/miembros` con documento, nombre, email, plan, usuario y contraseña | `201`: crea el miembro `ACTIVE` y su cuenta `MEMBER` con la contraseña en BCrypt; documento, email o usuario repetidos: `409 RN-11`. |
| CU-22 | Editar miembro | El miembro existe | `PUT /api/miembros/{id}` (nombre, email, plan) | `200`; email repetido: `409 RN-11`. |
| CU-23 | Suspender / activar miembro | El miembro existe | `PATCH /api/miembros/{id}/suspender` o `/activar` | Cambia el estado; un miembro suspendido no puede reservar (RN-05). |
| CU-24 | Eliminar miembro | El miembro no tiene reservas | `DELETE /api/miembros/{id}` | `200`, se borra también su cuenta; con reservas: `409 RN-12`. |
| CU-25 | Crear reserva para un miembro | Sala y miembro existen | `POST /api/reservas` con sala, miembro, inicio, fin, asistentes y servicios opcionales | `201` en `PENDING` con `costoSala`, `costoServicios` y `costoTotal`; si no cumple las reglas: `409 RN-01…RN-06`. |
| CU-26 | Buscar reservas | — | `GET /api/reservas` con exactamente un filtro: `?miembroId=`, `?salaId=&fecha=` o `?estado=` | Lista ordenada por inicio; varios filtros o ninguno: `400 SOLICITUD_INVALIDA`. |
| CU-27 | Gestionar el ciclo de una reserva | La reserva existe | Confirmar (`/confirmar`), completar (`/completar`), cancelar (`/cancelar`), agregar o quitar servicios (`/servicios`) | Transiciones válidas según RN-09; servicios solo en `PENDING` (RN-10); cancelación con cargo según RN-08. |
| CU-28 | Consultar el consumo de un miembro | El miembro existe | `GET /api/miembros/{id}/consumo?mes=yyyy-MM` | Horas incluidas, consumidas y en exceso, totales y cargos del mes. |

### Miembro (`MEMBER`)

| ID | Caso de uso | Precondición | Flujo principal | Resultado |
|---|---|---|---|---|
| CU-30 | Reservar para sí mismo | Miembro `ACTIVE`, con cupo en su plan | Desde la disponibilidad elige una sala libre y envía `POST /api/reservas` con su propio `miembroId` | `201` en `PENDING`; con el `miembroId` de otro: `403 ACCESO_DENEGADO`. |
| CU-31 | Ver sus reservas | — | `GET /api/reservas?miembroId=<el suyo>` y `GET /api/reservas/{id}` | Solo las suyas; la reserva de otro: `403` (escenario 9); otros filtros: `403`. |
| CU-32 | Agregar o quitar servicios a su reserva | Reserva suya en `PENDING` | `POST /api/reservas/{id}/servicios`, `DELETE /api/reservas/{id}/servicios/{servicioId}` | Recalcula `costoServicios` y `costoTotal`; si no está `PENDING`: `409 RN-10`. |
| CU-33 | Cancelar su reserva | Reserva suya `PENDING` o `CONFIRMED`, faltan 2 h o más | `POST /api/reservas/{id}/cancelar` | `CANCELLED` con cargo 0 (24 h o más) o 50 % del costo de sala (menos de 24 h); con menos de 2 h: `409 RN-08`. |
| CU-34 | Ver su consumo mensual | — | `GET /api/miembros/{suyo}/consumo?mes=yyyy-MM` | `200`; el consumo de otro miembro: `403`. |

Un miembro **no** puede: modificar catálogos, gestionar miembros, confirmar ni completar reservas (ni siquiera las
suyas), ni listar reservas por sala o por estado.

### Sistema

| ID | Caso de uso | Disparador | Resultado |
|---|---|---|---|
| CU-40 | Validar el token | Cada petición a `/api/**` y `/auth/perfil` | Token ausente, alterado o vencido: `401 NO_AUTENTICADO` (escenario 10). |
| CU-41 | Aplicar permisos por rol y por dueño | Cada operación protegida | `403 ACCESO_DENEGADO` si el rol no alcanza o el recurso no es del miembro (RN-13). |
| CU-42 | Calcular costos | Crear una reserva o cambiar sus servicios | `costoSala` según horas incluidas y descuento del plan (RN-07), `costoServicios` con el precio aplicado, `costoTotal`. |
| CU-43 | Serializar reservas simultáneas | Dos `POST /api/reservas` a la misma sala y hora | Una `201` y otra `409 RN-01` (escenario 13), gracias al bloqueo pesimista de la sala. |

## Diagrama de casos de uso

```mermaid
flowchart LR
    administrador([Administrador<br/>ADMIN])
    recep([Recepcionista<br/>RECEPTIONIST])
    miembro([Miembro<br/>MEMBER])
    sistema([Sistema])

    subgraph CoWorkHub
        direction TB
        login(Iniciar sesión y ver perfil)
        catLeer(Consultar catálogos)
        disp(Buscar disponibilidad)
        catGest(Gestionar sedes, salas, equipamientos,<br/>servicios adicionales y planes)
        miemGest(Registrar, editar, suspender/activar<br/>y eliminar miembros)
        resCrear(Crear reserva)
        resBuscar(Buscar reservas por miembro,<br/>sala y fecha o estado)
        resCiclo(Confirmar y completar reservas)
        resServ(Agregar / quitar servicios)
        resCancel(Cancelar reserva)
        consumo(Consultar consumo mensual)
        propias(Ver sus propias reservas)
        token(Validar JWT y permisos RN-13)
        costos(Calcular costos RN-07 y cargos RN-08)
        lock(Bloquear la sala ante reservas simultáneas)
    end

    administrador --- catGest
    administrador --- recep
    recep --- miemGest
    recep --- resBuscar
    recep --- resCiclo
    recep --- resCrear
    recep --- resServ
    recep --- resCancel
    recep --- consumo
    recep --- login
    recep --- catLeer
    recep --- disp
    miembro --- login
    miembro --- catLeer
    miembro --- disp
    miembro --- resCrear
    miembro --- propias
    miembro --- resServ
    miembro --- resCancel
    miembro --- consumo
    sistema --- token
    sistema --- costos
    sistema --- lock
    resCrear -. incluye .-> costos
    resCrear -. incluye .-> lock
    resServ -. incluye .-> costos
```

En el diagrama, la línea `administrador --- recep` indica que el administrador hereda todos los casos de uso del
recepcionista. El miembro opera solo sobre sus propios datos: sus reservas, su `miembroId` y su consumo.
