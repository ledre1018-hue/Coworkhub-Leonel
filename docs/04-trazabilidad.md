# 04 · Matriz de trazabilidad

Esta matriz cruza cada requerimiento funcional (RF) y cada regla de negocio (RN) con el endpoint que la expone, la
clase que la implementa y la prueba automatizada que la verifica. Las rutas de las pruebas son relativas a
`src/test/java/com/coworkhub/`, y la columna "Escenario" remite a `docs/escenarios.sh` y a la colección de Postman.

## Requerimientos funcionales

El código identifica seis requerimientos: RF-01, RF-02, RF-04, RF-05, RF-07 y RF-08. Las etiquetas **RF-03** y
**RF-06** no aparecen en el código ni en las instrucciones de las fases, así que no se les asigna contenido aquí
(ver la nota al final).

| RF | Descripción | Endpoints | Implementación | Pruebas que lo verifican |
|---|---|---|---|---|
| RF-01 | Catálogos: sedes, salas (con equipamiento), equipamientos, servicios adicionales y planes | `GET/POST /api/sedes`, `GET/PUT/DELETE /api/sedes/{id}` y lo mismo para `/api/salas` (`?sedeId=`), `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes` | `SedeController`…`PlanController` → `SedeServiceImpl`, `SalaServiceImpl`, `EquipamientoServiceImpl`, `ServicioAdicionalServiceImpl`, `PlanServiceImpl` | `presentation/CatalogoYMiembrosApiTest` (`crearSedeSinNombreResponde400ConCuerpoDeError`, `crearPlanConNombreRepetidoResponde409RN11`, `eliminarSedeConSalasResponde409RN12`, `idInexistenteResponde404`, `salaCreadaConEquipamientoIdsQuedaConSuEquipamiento`) |
| RF-02 | Miembros: registrar (con su cuenta MEMBER), listar con filtros `?nombre=` y `?estado=`, editar, suspender/activar, eliminar | `GET/POST /api/miembros`, `GET/PUT/DELETE /api/miembros/{id}`, `PATCH /api/miembros/{id}/suspender`, `PATCH /api/miembros/{id}/activar` | `MiembroController` → `MiembroServiceImpl` | `presentation/CatalogoYMiembrosApiTest` (`registrarMiembroCreaCuentaMemberConHashBCrypt`, `filtrarMiembrosSuspendidosDevuelveSoloSuspendidos`), `presentation/SeguridadTest.recepcionistaPuedeCrearUnMiembro` |
| RF-04 | Disponibilidad de salas por sede, fecha, franja horaria, capacidad mínima y equipamiento | `GET /api/disponibilidad` | `DisponibilidadController` → `DisponibilidadServiceImpl` → `RoomRepository.findDisponibles` | `presentation/ReservasEscenariosTest.disponibilidadExcluyeTraslapesYAceptaContiguas` |
| RF-05 | Reservas: crear (con servicios), consultar, listar por un filtro, agregar o quitar servicios, confirmar, completar y cancelar | `POST/GET /api/reservas`, `GET /api/reservas/{id}`, `POST/DELETE /api/reservas/{id}/servicios[/{servicioId}]`, `POST /api/reservas/{id}/confirmar`, `/completar` y `/cancelar` | `ReservaController` → `ReservaServiceImpl`, `CalculadoraCostoConPlan` | `presentation/ReservasEscenariosTest`, `presentation/ReservasRelojFijoTest`, `presentation/ReservaConcurrenciaTest` (escenarios 1 a 8, 11 y 13); `listarReservasExigeExactamenteUnFiltro`; `presentation/ReservasValidacionesTest` (RN-03 a RN-06) |
| RF-07 | Consumo mensual del miembro | `GET /api/miembros/{id}/consumo?mes=yyyy-MM` | `MiembroController` → `ConsumoServiceImpl`, `ReglasConsumo` | `presentation/ReservasRelojFijoTest.horasIncluidasVsExcesoConDescuentoYConsumoDelMes`, `presentation/ReservasEscenariosTest.consumoConMesInvalidoResponde400YMiembroInexistente404`, `presentation/SeguridadTest.memberVeSuConsumoPeroNoElDeOtro` |
| RF-08 | Autenticación con JWT y perfil del usuario | `POST /auth/login`, `GET /auth/perfil` | `AuthController` → `AuthServiceImpl`, `JwtService`, `JwtAuthenticationFilter`, `SecurityConfig` | `presentation/SeguridadTest` (`loginCorrectoDevuelveTokenBearer`, `loginIncorrectoResponde401ConCuerpoDeError`, `perfilDevuelveUsuarioRolYMiembro`, escenario 10), `persistence/ImportSqlDataTest.lasClavesDeLosCuatroUsuariosSonBCryptYCoinciden` |
| Frontend | Interfaz web HTML/CSS/JS con vistas por rol | `/`, `/index.html`, `/app.html`, `/css/**`, `/js/**` | `src/main/resources/static`, `SecurityConfig` (rutas públicas) | `presentation/FrontendEstaticoTest` |
| Documentación | OpenAPI / Swagger UI | `/doc/swagger-ui.html`, `/v3/api-docs` | `OpenApiConfig`, anotaciones de los controladores | `presentation/OpenApiDocsTest` |

## Reglas de negocio

| RN | Regla (como está implementada) | Endpoint | Implementación | Pruebas que la verifican | Escenario | Cubierta |
|---|---|---|---|---|---|---|
| RN-01 | Una sala no puede tener dos reservas `PENDING`/`CONFIRMED` que se crucen; que una termine cuando empieza la otra **no** es cruce | `POST /api/reservas` | `ReservaServiceImpl.crear` + `BookingRepository.countOverlapping` + `RoomRepository.findByIdForUpdate` (lock pesimista) | `ReservasEscenariosTest.escenario2TraslapeResponde409RN01`, `escenario3ReservaContiguaResponde201`; `ReservaConcurrenciaTest.escenario13DosSolicitudesSimultaneasUna201YOtra409`; `persistence/PersistenceConstraintsTest.consultaDeCruceCuentaUnoSiSeCruzaYCeroSiSoloSeTocan` | 2, 3, 13 | ✅ |
| RN-02 | Duración entre 30 min y 8 h, en múltiplos de 30 min, fin posterior al inicio y el mismo día | `POST /api/reservas` | `ReservaServiceImpl.validarDuracion` | `ReservasRelojFijoTest.escenario4DuracionDe45MinutosOFueraDeHorarioResponde409` | 4 | ✅ |
| RN-03 | Dentro del horario de la sede, en el futuro y con la anticipación mínima (`coworkhub.min-advance-hours`, 1 h) | `POST /api/reservas` | `ReservaServiceImpl.validarHorario`, `ConfiguracionNegocio` | `ReservasRelojFijoTest.escenario4DuracionDe45MinutosOFueraDeHorarioResponde409` (fuera de horario y sin anticipación), `ReservasValidacionesTest.rn03ReservaQueEmpiezaEnMenosDeUnaHoraResponde409` (anticipación mínima: 30 min → 409, 1 h → 201) | 4 | ✅ |
| RN-04 | La sala debe estar activa y los asistentes no pueden superar su capacidad | `POST /api/reservas` | `ReservaServiceImpl.validarSala` | `ReservasValidacionesTest.rn04ReservarUnaSalaInactivaResponde409`, `rn04ReservarConMasAsistentesQueLaCapacidadResponde409` | — | ✅ |
| RN-05 | Solo un miembro `ACTIVE` puede reservar (un `SUSPENDED` no) | `POST /api/reservas` | `ReservaServiceImpl.validarMiembro` | `ReservasValidacionesTest.rn05UnMiembroSuspendidoNoPuedeReservar` | — | ✅ |
| RN-06 | Reservas activas futuras (`PENDING`/`CONFIRMED`) por debajo del máximo del plan | `POST /api/reservas` | `ReservaServiceImpl.validarMiembro` + `BookingRepository.countActiveFutureByMember` | `ReservasValidacionesTest.rn06UnMiembroEnElMaximoDeSuPlanNoPuedeReservarOtra` | — | ✅ |
| RN-07 | Costo de sala = horas en exceso × tarifa × (1 − descuento/100); costo de servicios con el precio aplicado; total = sala + servicios | `POST /api/reservas`, `/servicios`, `GET .../consumo` | `CalculadoraCostoConPlan` (`@Primary`), `CalculadoraTarifaPlena` (`@Qualifier`), `ReglasConsumo`, `ReservaServiceImpl.recalcularTotales` | `ReservasRelojFijoTest.escenario1ReservaConDosServiciosCalculaLosCostos`, `horasIncluidasVsExcesoConDescuentoYConsumoDelMes`, `elPrecioAplicadoNoCambiaSiCambiaElPrecioDelServicio` | 1 | ✅ |
| RN-08 | Cancelar con 24 h o más: cargo 0; con menos de 24 h y al menos 2 h: 50 % del costo de sala; con menos de 2 h (o ya empezada): no se puede | `POST /api/reservas/{id}/cancelar` | `ReservaServiceImpl.cancelar` | `ReservasEscenariosTest.escenario5CancelarCon30HorasNoTieneCargo`, `escenario6CancelarCon5HorasCobraElCincuentaPorCiento`, `escenario7CancelarConMenosDe2HorasResponde409RN08YNoCambiaNada` | 5, 6, 7 | ✅ |
| RN-09 | Transiciones válidas: PENDING→CONFIRMED→COMPLETED y PENDING/CONFIRMED→CANCELLED | `/confirmar`, `/completar`, `/cancelar` | `ReservaServiceImpl.exigirEstado` | `ReservasEscenariosTest.escenario8ConfirmarUnaCanceladaResponde409RN09` | 8 | ✅ |
| RN-10 | Los servicios solo se agregan o quitan mientras la reserva está `PENDING` | `POST /api/reservas/{id}/servicios`, `DELETE .../servicios/{servicioId}` | `ReservaServiceImpl.buscarPendiente` | `ReservasRelojFijoTest.elPrecioAplicadoNoCambiaSiCambiaElPrecioDelServicio` (agregar a una `CONFIRMED` → 409 RN-10) | — | ✅ |
| RN-11 | Unicidad: nombre de sala por sede; nombres de equipamiento, servicio y plan; documento, email y usuario del miembro | `POST`/`PUT` de catálogos y miembros | `duplicado(...)` en `SalaServiceImpl`, `EquipamientoServiceImpl`, `ServicioAdicionalServiceImpl`, `PlanServiceImpl`, `MiembroServiceImpl` + restricciones `UNIQUE` | `CatalogoYMiembrosApiTest.crearPlanConNombreRepetidoResponde409RN11`, `persistence/PersistenceConstraintsTest.documentNumberRepetidoFalla` | — | ✅ |
| RN-12 | No se elimina lo que está en uso: sede con salas, sala con reservas, equipamiento asignado, servicio usado, plan con miembros, miembro con reservas | `DELETE` de catálogos y miembros | `eliminar(...)` en `SedeServiceImpl`, `SalaServiceImpl`, `EquipamientoServiceImpl`, `ServicioAdicionalServiceImpl`, `PlanServiceImpl`, `MiembroServiceImpl` | `ReservasEscenariosTest.escenario11EliminarSalaConReservasFuturasResponde409RN12`, `CatalogoYMiembrosApiTest.eliminarSedeConSalasResponde409RN12` | 11 | ✅ |
| RN-13 | Permisos por rol y por dueño: catálogos de escritura solo ADMIN; miembros solo personal (o el propio miembro en `GET /{id}` y `/consumo`); un MEMBER solo opera sus reservas; confirmar y completar solo el personal. Sin token o con un token inválido: 401; sin permiso: 403 `ACCESO_DENEGADO` | Todos los de `/api/**` | `SecurityConfig`, `Permisos` (expresiones `@PreAuthorize`), `ControlAcceso` (`@acceso`), `JwtAuthenticationFilter`, `RespuestaErrorSeguridad` | `presentation/SeguridadTest` (`escenario9AnaNoPuedeVerLaReservaDeLuis`, `escenario10SinTokenResponde401`, `escenario10TokenAlteradoResponde401`, `escenario10TokenVencidoResponde401`, `memberNoPuedeCrearSedes`, `memberNoPuedeConfirmarReservas`, `memberVeSuConsumoPeroNoElDeOtro`, `memberSoloOperaSobreSusReservas`, `adminPuedeConsultarTodo`, `recepcionistaPuedeCrearUnMiembro`) | 9, 10 | ✅ |

## Escenarios de aceptación

| Escenario | Regla | Prueba JUnit | `docs/escenarios.sh` / Postman |
|---|---|---|---|
| 1. Reservar una sala con 2 servicios → 201 con costo | RN-07 | `ReservasRelojFijoTest.escenario1…` | ✅ |
| 2. Traslape → 409 RN-01 | RN-01 | `ReservasEscenariosTest.escenario2…` | ✅ |
| 3. Reserva contigua 10:00–11:00 → 201 | RN-01 | `ReservasEscenariosTest.escenario3…` | ✅ |
| 4. Duración de 45 min o fuera de horario → 409 | RN-02, RN-03 | `ReservasRelojFijoTest.escenario4…` | ✅ |
| 5. Cancelar con 30 h → cargo 0 | RN-08 | `ReservasEscenariosTest.escenario5…` | ✅ |
| 6. Cancelar con 5 h → 50 % | RN-08 | `ReservasEscenariosTest.escenario6…` | ✅ |
| 7. Cancelar con 1 h → 409 RN-08 | RN-08 | `ReservasEscenariosTest.escenario7…` | ✅ |
| 8. Confirmar una CANCELLED → 409 RN-09 | RN-09 | `ReservasEscenariosTest.escenario8…` | ✅ |
| 9. Un miembro ve la reserva de otro → 403 | RN-13 | `SeguridadTest.escenario9…` | ✅ |
| 10. Sin token o con un token alterado → 401 | RN-13 | `SeguridadTest.escenario10…` (también con un token vencido) | ✅ |
| 11. Eliminar una sala con reservas futuras → 409 RN-12 | RN-12 | `ReservasEscenariosTest.escenario11…` | ✅ |
| 12. Crear una sede sin nombre → 400 | Validación | `CatalogoYMiembrosApiTest.crearSedeSinNombreResponde400ConCuerpoDeError` | ✅ |
| 13. Dos solicitudes simultáneas → una 201 y una 409 | RN-01 | `ReservaConcurrenciaTest.escenario13…` | ✅ (en paralelo en el script; secuencial en Postman) |
| 14. `?estado=SUSPENDED` → solo suspendidos | RF-02 | `CatalogoYMiembrosApiTest.filtrarMiembrosSuspendidosDevuelveSoloSuspendidos` | ✅ |

## Reglas y requerimientos sin cobertura completa

- **RN-01 a RN-13:** todas las reglas tienen al menos una prueba automatizada. RN-03 (anticipación mínima), RN-04,
  RN-05 y RN-06 se cubren en `presentation/ReservasValidacionesTest`, con un `Clock` fijo y rollback de cada test.
- **RF-03 y RF-06**: el código no usa esas etiquetas y ninguna fase las definió, así que no se pueden mapear sin
  inventar su contenido. Si el enunciado del proyecto las define, hay que completar esta matriz con esa definición.
