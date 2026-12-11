# 05 · Supuestos y alcance

Este documento recoge las decisiones que el enunciado dejaba abiertas y cómo quedaron resueltas en el código, y
qué queda fuera del alcance de esta versión.

## Supuestos de negocio

### Planes y costos (RN-07)

1. **El descuento por exceso es un porcentaje de 0 a 100** (`overage_discount DECIMAL(5,2)`): `20.00` = 20 %. Se
   valida con `@DecimalMin("0")` y `@DecimalMax("100")`, y el factor que se aplica es `1 − descuento/100`.
2. **Solo se cobran las horas en exceso.** Las horas de la reserva que caben dentro de las horas incluidas que le
   quedan al miembro en el mes cuestan 0. Las demás se cobran a la tarifa de la sala con el descuento del plan. Una
   reserva puede quedar en parte incluida y en parte cobrada.
3. **El mes de una reserva es el de su fecha de inicio.** El consumo de un mes suma las reservas que *empiezan* en
   ese mes.
4. **Qué cuenta como horas consumidas:** las reservas `PENDING`, `CONFIRMED` y `COMPLETED` del mes, más las
   canceladas *con cargo* (menos de 24 h; marca `late_cancellation`). Las canceladas con 24 h o más de anticipación
   no consumen horas.
5. **Las horas no se devuelven en una cancelación con cargo.** Si se cancela con menos de 24 h, se cobra el 50 %
   del `costoSala` de esa reserva y sus horas siguen contando en el consumo del mes.
6. **El costo de sala se calcula una sola vez, al crear la reserva**, con el consumo del mes en ese momento. No se
   recalcula si después se cancelan o se crean otras reservas del mismo mes.
7. **El precio de los servicios se congela en la reserva** (`applied_unit_price`). Si después cambia el precio del
   servicio, las reservas existentes conservan el precio con el que se agregó.
8. **El cargo de cancelación se calcula solo sobre el costo de sala**, sin incluir los servicios.
9. **Todos los montos son `BigDecimal` con 2 decimales** y redondeo `HALF_UP`.
10. **En los datos de prueba, el plan Básico tiene 0 horas incluidas** (y 0 % de descuento). Así, todas sus horas
    se cobran y se pueden ver costos de sala distintos de 0 (Luis y Diego). Los planes Profesional (40 h) y
    Empresarial (100 h) no superan sus horas en los datos de `import.sql`, así que el costo de sala de sus reservas
    es 0.

### Reservas

11. **Intervalos semiabiertos `[inicio, fin)`:** una reserva que termina a las 10:00 no se cruza con otra que
    empieza a las 10:00 (escenario 3).
12. **Duración:** entre 30 min y 8 h, en múltiplos de 30 min, y empieza y termina el mismo día (RN-02).
13. **Horario:** la reserva completa debe quedar entre la hora de apertura y la de cierre de la sede (RN-03), y
    empezar al menos `coworkhub.min-advance-hours` (1 h) después del momento actual.
14. **Las reservas nuevas siempre empiezan en `PENDING`** y el personal las confirma.
15. **Completar no exige que la reserva haya terminado:** basta con que esté `CONFIRMED`. Tampoco hay un proceso
    automático que marque como completadas las reservas que ya pasaron.
16. **Una reserva que ya empezó no se puede cancelar** (RN-08, mismo error que con menos de 2 h).
17. **Las reservas solo se listan con un filtro a la vez** (`?miembroId=`, `?salaId=&fecha=` o `?estado=`). Sin
    filtro o con varios, la respuesta es `400`.
18. **Las reservas simultáneas a la misma sala se serializan** con un bloqueo pesimista de la fila de la sala
    (`SELECT … FOR UPDATE`) y aislamiento `READ_COMMITTED`: la segunda solicitud ve la primera y responde
    `409 RN-01`.
19. **La hora del sistema es la de la JVM** (zona horaria del servidor, America/Bogota en el entorno de
    desarrollo) y se obtiene de un `Clock` inyectado. La conexión JDBC usa `connectionTimeZone=LOCAL`, así que
    MySQL guarda las mismas fechas que ve la aplicación.

### Disponibilidad

20. **La disponibilidad no valida el horario de la sede ni la anticipación mínima:** devuelve las salas activas sin
    reservas que se crucen en la franja pedida, aunque la franja esté fuera de horario o en el pasado. Esas reglas
    se validan al crear la reserva.
21. **Si no se envía `capacidadMinima`, se usa 1**, y con `equipamientoIds` la sala debe tener *todos* los
    equipamientos pedidos.

### Miembros y seguridad

22. **Registrar un miembro crea también su cuenta** con rol `MEMBER` y la contraseña cifrada con BCrypt. Eliminar
    el miembro elimina también su cuenta.
23. **Un miembro suspendido puede iniciar sesión** y consultar sus datos, pero no puede crear reservas (RN-05).
24. **El token JWT dura 60 minutos** (`coworkhub.jwt.expiration-minutes`), se firma con HS256 y no hay refresh
    token. El rol y el `miembroId` se leen del token: un cambio de rol o una suspensión no invalida los tokens ya
    emitidos hasta que expiran.
25. **El secreto JWT sale de `JWT_SECRET`.** El valor por defecto de `application.properties` es solo para
    desarrollo. La aplicación no arranca si el secreto tiene menos de 32 caracteres.
26. **Errores de seguridad:** `401 NO_AUTENTICADO` si falta el token o es inválido, está vencido o fue alterado;
    `403 ACCESO_DENEGADO` si el rol no alcanza o el recurso es de otro miembro. Un id que no existe sigue dando
    `404`.
27. **Un MEMBER no puede confirmar ni completar** reservas, ni siquiera las suyas, ni listar reservas por sala o por
    estado.

### Datos y base de datos

28. **`ddl-auto=create`:** en cada arranque Hibernate borra y vuelve a crear el esquema y ejecuta `import.sql`. Los
    datos de prueba son relativos al momento del arranque (`NOW()`, `CURDATE()`): por ejemplo, la reserva 2 empieza
    5 h después de arrancar.
29. **`migration.sql` es una copia de referencia de `import.sql`.** Hibernate solo ejecuta `import.sql`.

## Fuera del alcance

- Pagos, facturación y pasarela de pago: los costos se calculan y se muestran, pero no se cobran.
- Notificaciones (correo, SMS) y recordatorios de reservas.
- Registro autónomo de usuarios, recuperación o cambio de contraseña, refresh tokens y revocación de tokens
  (logout del lado del servidor).
- Reservas recurrentes o de varios días, listas de espera y reprogramación (para cambiar el horario hay que
  cancelar y crear otra).
- Cierre automático de reservas (no hay tareas programadas que completen las reservas pasadas ni que gestionen las
  inasistencias).
- Horarios por día de la semana, festivos o cierres temporales de una sede: el horario es el mismo todos los días.
- Gestión de cuentas del personal (ADMIN, RECEPTIONIST) desde la API: solo existen las de `import.sql`.
- Paginación y ordenamiento configurable en los listados.
- Migraciones de esquema versionadas (Flyway o Liquibase) y un esquema persistente entre arranques.
- Despliegue en producción: HTTPS, CORS para otros orígenes, gestión de secretos y monitoreo más allá de
  `/actuator/health`.
- Internacionalización: los mensajes están en español y los montos en una sola moneda (pesos colombianos en los
  datos de prueba).
