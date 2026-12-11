# 02 · Glosario

Términos del dominio de CoWorkHub. Entre paréntesis está el nombre que tiene cada término en el código: la entidad
JPA y la tabla en inglés, y los DTO de la API en español.

| Término | En el código | Definición |
|---|---|---|
| **Sede** | `Location` / `locations` · `/api/sedes` | Espacio físico de coworking en una ciudad, con dirección y **horario de atención** (`horaApertura`–`horaCierre`). Toda reserva debe quedar dentro de ese horario (RN-03). Ej.: CoWorkHub Centro, 07:00–21:00. |
| **Sala** | `Room` / `rooms` · `/api/salas` | Espacio reservable de una sede, con **tipo**, **capacidad** (máximo de asistentes), **tarifa por hora** y bandera **activa**. Su nombre es único dentro de la sede (RN-11). Solo las salas activas se pueden reservar (RN-04). |
| **Tipo de sala** | `RoomType` | `MEETING_ROOM` (sala de reuniones), `PRIVATE_OFFICE` (oficina privada) o `DESK` (escritorio). |
| **Equipamiento** | `Equipment` / `equipment` · `/api/equipamientos` | Recurso físico de una sala (proyector, pizarra, videoconferencia, monitor externo). Una sala tiene varios y uno puede estar en varias salas (tabla `room_equipment`). La disponibilidad puede exigir que la sala tenga todos los equipamientos pedidos. |
| **Servicio adicional** | `AdditionalService` / `additional_services` · `/api/servicios-adicionales` | Servicio que se agrega a una reserva y se cobra por unidad (café, impresión, catering), con un **precio unitario** vigente. |
| **Plan de membresía** | `MembershipPlan` / `membership_plans` · `/api/planes` | Condiciones comerciales del miembro: **horas incluidas por mes**, **descuento por exceso** y **máximo de reservas activas**. Ej.: Básico (0 h, 0 %, 2), Profesional (40 h, 10 %, 5), Empresarial (100 h, 20 %, 10). |
| **Horas incluidas** | `includedHoursPerMonth` · `horasIncluidasMes` | Horas de sala que el plan cubre cada mes sin costo. Mientras el consumo del mes no las supere, el costo de sala es 0. |
| **Horas consumidas** | `ReglasConsumo.horasConsumidas` · `horasConsumidas` | Suma de las horas de las reservas del miembro que empiezan en el mes y siguen vigentes (`PENDING`, `CONFIRMED`, `COMPLETED`), más las canceladas con cargo. Las canceladas sin cargo no cuentan. |
| **Horas en exceso** | `horasExceso` | Parte del consumo del mes que supera las horas incluidas. Solo las horas en exceso se cobran. |
| **Descuento por exceso** | `overageDiscount` · `descuentoExcedente` | Porcentaje (0–100) que se descuenta de la tarifa de la sala en las horas en exceso: `20.00` significa 20 %. |
| **Máximo de reservas activas** | `maxActiveBookings` · `maxReservasActivas` | Cuántas reservas futuras `PENDING` o `CONFIRMED` puede tener a la vez un miembro (RN-06). |
| **Miembro** | `Member` / `members` · `/api/miembros` | Cliente del coworking, con documento y email únicos, nombre completo, **estado** y plan. Puede tener una **cuenta de usuario** (rol `MEMBER`) para entrar a la aplicación. |
| **Estado del miembro** | `MemberStatus` | `ACTIVE` (puede reservar) o `SUSPENDED` (no puede crear reservas, RN-05). |
| **Cuenta de usuario** | `UserAccount` / `user_accounts` | Credenciales de acceso: usuario único, contraseña cifrada con BCrypt y **rol**. Las del personal (`leonel` y `recepcion`) no están ligadas a un miembro. |
| **Rol** | `Role` | `ADMIN`, `RECEPTIONIST` o `MEMBER`. Determina qué operaciones están permitidas (RN-13). |
| **Reserva** | `Booking` / `bookings` · `/api/reservas` | Uso de una sala por un miembro en un intervalo `[inicio, fin)` del mismo día, con número de **asistentes**, **estado** y sus costos (`costoSala`, `costoServicios`, `costoTotal`, `cargoCancelacion`). |
| **Estado de la reserva** | `BookingStatus` | `PENDING` (creada), `CONFIRMED` (confirmada por el personal), `COMPLETED` (atendida) o `CANCELLED` (cancelada). Transiciones válidas: PENDING→CONFIRMED→COMPLETED y PENDING/CONFIRMED→CANCELLED (RN-09). |
| **Reserva activa** | `countActiveFutureByMember` | Reserva `PENDING` o `CONFIRMED` que todavía no ha empezado. Es la que cuenta para el máximo del plan. |
| **Traslape** | `countOverlapping` | Dos reservas `PENDING` o `CONFIRMED` de la misma sala cuyos intervalos se cruzan (`inicio < finOtra` y `fin > inicioOtra`). Que una termine justo cuando empieza la otra **no** es traslape (RN-01, escenario 3). |
| **Ítem de reserva** | `BookingItem` / `booking_items` · `servicios[]` | Línea de un servicio adicional dentro de una reserva: **cantidad** y **precio aplicado**. |
| **Precio aplicado** | `appliedUnitPrice` · `precioAplicado` | Precio unitario del servicio en el momento en que se agregó a la reserva. Si después cambia el precio del servicio, las reservas existentes no cambian. |
| **Costo de sala** | `roomCost` · `costoSala` | Horas en exceso de la reserva × tarifa por hora × (1 − descuento/100), redondeado a 2 decimales. Se calcula al crear la reserva (RN-07). |
| **Costo de servicios** | `servicesCost` · `costoServicios` | Suma de cantidad × precio aplicado de los ítems de la reserva. |
| **Costo total** | `totalCost` · `costoTotal` | Costo de sala + costo de servicios. |
| **Cargo de cancelación** | `cancellationFee` · `cargoCancelacion` | Lo que se cobra al cancelar: 0 si faltan 24 h o más; el 50 % del costo de sala si faltan menos de 24 h y al menos 2 h. Con menos de 2 h no se puede cancelar (RN-08). |
| **Cancelación tardía** | `lateCancellation` | Marca interna de las reservas canceladas con cargo: sus horas siguen contando como consumidas en el mes. |
| **Consumo mensual** | `ConsumoResponse` · `/api/miembros/{id}/consumo?mes=` | Resumen del mes de un miembro: horas incluidas, consumidas y en exceso, total de salas y de servicios de las reservas vigentes, cargos por cancelación y cantidad de reservas que consumen horas. |
| **Disponibilidad** | `/api/disponibilidad` | Consulta de las salas activas de una sede que están libres en una fecha y franja horaria, con capacidad mínima y equipamientos opcionales. |
| **Anticipación mínima** | `coworkhub.min-advance-hours` | Horas mínimas entre el momento actual y el inicio de una reserva nueva (1 h, configurable; RN-03). |
| **Token JWT** | `JwtService` | Credencial firmada con HS256 que se obtiene en el login. Dura 60 minutos e incluye `sub` (usuario), `rol` y `miembroId`. |
| **Cuerpo de error** | `ErrorResponse` | Formato único de todos los errores: `{"error": mensaje, "codigo": "RN-01" / "VALIDACION" / "NO_AUTENTICADO" / ..., "timestamp": UTC}`. |
