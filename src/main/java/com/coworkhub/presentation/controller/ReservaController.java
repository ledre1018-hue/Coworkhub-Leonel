package com.coworkhub.presentation.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.ReservaService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.ReservaRequest;
import com.coworkhub.presentation.dto.ReservaResponse;
import com.coworkhub.presentation.dto.ServicioReservaRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/reservas")
@Tag(name = "Reservas", description = "Reservas: creación con costos, servicios, estados y cancelación (RF-05, RN-01 a RN-10)")
public class ReservaController {

	private static final String EJEMPLO_CREAR = """
			{
			  "salaId": 1,
			  "miembroId": 1,
			  "inicio": "2030-06-04T10:00:00",
			  "fin": "2030-06-04T12:00:00",
			  "asistentes": 4,
			  "servicios": [
			    { "servicioId": 1, "cantidad": 3 },
			    { "servicioId": 3, "cantidad": 2 }
			  ]
			}""";

	private static final String EJEMPLO_CREAR_SIN_SERVICIOS = """
			{
			  "salaId": 4,
			  "miembroId": 3,
			  "inicio": "2030-06-05T09:00:00",
			  "fin": "2030-06-05T10:30:00",
			  "asistentes": 6
			}""";

	private final ReservaService service;

	public ReservaController(ReservaService service) {
		this.service = service;
	}

	@Operation(summary = "Crear una reserva", description = "Crea la reserva en estado PENDING. Un MEMBER solo puede reservar con su propio miembroId (si no, 403). Valida RN-02 (duración de 30 min a 8 h en múltiplos de 30, mismo día), RN-03 (horario de la sede, en el futuro y con la anticipación mínima), RN-04 (sala activa y capacidad), RN-05 (miembro ACTIVE), RN-06 (máximo de reservas activas del plan) y RN-01 (sin traslape, también con solicitudes simultáneas). Calcula costoSala con las horas incluidas del plan y el descuento en exceso (RN-07) y guarda el precio vigente de cada servicio." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Reserva creada en estado PENDING"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_RESERVA))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "sala", value = ApiDoc.E404),
							@ExampleObject(name = "miembro", value = ApiDoc.E404_MIEMBRO),
							@ExampleObject(name = "servicio", value = ApiDoc.E404_SERVICIO) })),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "RN-01 traslape", value = ApiDoc.E409_RN01),
							@ExampleObject(name = "RN-02 duración", value = ApiDoc.E409_RN02),
							@ExampleObject(name = "RN-03 horario", value = ApiDoc.E409_RN03),
							@ExampleObject(name = "RN-04 sala", value = ApiDoc.E409_RN04),
							@ExampleObject(name = "RN-05 miembro", value = ApiDoc.E409_RN05),
							@ExampleObject(name = "RN-06 máximo", value = ApiDoc.E409_RN06) })) })
	@PreAuthorize(Permisos.CREAR_RESERVA_PROPIA)
	@PostMapping
	public ResponseEntity<ReservaResponse> crear(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Reserva a crear; servicios es opcional", required = true,
					content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ReservaRequest.class), examples = {
							@ExampleObject(name = "Con dos servicios", value = EJEMPLO_CREAR),
							@ExampleObject(name = "Sin servicios", value = EJEMPLO_CREAR_SIN_SERVICIOS) }))
			@Valid @RequestBody ReservaRequest request) {
		ReservaResponse creada = service.crear(request);
		return ResponseEntity.created(URI.create("/api/reservas/" + creada.id())).body(creada);
	}

	@Operation(summary = "Obtener una reserva", description = "Devuelve la reserva con sus costos y servicios." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva encontrada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_RESERVA))) })
	@PreAuthorize(Permisos.RESERVA_PROPIA)
	@GetMapping("/{id}")
	public ReservaResponse obtener(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Listar reservas", description = "Requiere exactamente UNO de estos filtros: ?miembroId= | ?salaId= junto con ?fecha= | ?estado=. Sin filtro o con una combinación inválida responde 400. Un MEMBER solo puede usar ?miembroId= con su propio id; los filtros ?salaId=&fecha= y ?estado= son solo para ADMIN y RECEPTIONIST (403)." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reservas que cumplen el filtro, ordenadas por inicio"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_FILTROS))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "miembro", value = ApiDoc.E404_MIEMBRO),
							@ExampleObject(name = "sala", value = ApiDoc.E404) })) })
	@PreAuthorize(Permisos.LISTAR_RESERVAS)
	@GetMapping
	public List<ReservaResponse> listar(
			@Parameter(description = "Filtro 1: reservas del miembro", example = "1") @RequestParam(required = false) Long miembroId,
			@Parameter(description = "Filtro 2: reservas de la sala (junto con fecha)", example = "1") @RequestParam(required = false) Long salaId,
			@Parameter(description = "Filtro 2: fecha yyyy-MM-dd (junto con salaId)", example = "2030-06-04")
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@Parameter(description = "Filtro 3: estado de la reserva", example = "PENDING") @RequestParam(required = false) BookingStatus estado) {
		return service.listar(miembroId, salaId, fecha, estado);
	}

	@Operation(summary = "Agregar un servicio a la reserva", description = "Agrega el servicio con el precio vigente; si ya está en la reserva suma la cantidad y conserva su precio aplicado. Recalcula costoServicios y costoTotal. Solo mientras la reserva está PENDING (409 RN-10)." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva actualizada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "reserva", value = ApiDoc.E404_RESERVA),
							@ExampleObject(name = "servicio", value = ApiDoc.E404_SERVICIO) })),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN10))) })
	@PreAuthorize(Permisos.RESERVA_PROPIA)
	@PostMapping("/{id}/servicios")
	public ReservaResponse agregarServicio(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id, @Valid @RequestBody ServicioReservaRequest request) {
		return service.agregarServicio(id, request);
	}

	@Operation(summary = "Quitar un servicio de la reserva", description = "Quita el servicio y recalcula costoServicios y costoTotal. Solo mientras la reserva está PENDING (409 RN-10). Responde la reserva actualizada." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva actualizada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "reserva", value = ApiDoc.E404_RESERVA),
							@ExampleObject(name = "servicio", value = ApiDoc.E404_SERVICIO) })),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN10))) })
	@PreAuthorize(Permisos.RESERVA_PROPIA)
	@DeleteMapping("/{id}/servicios/{servicioId}")
	public ReservaResponse quitarServicio(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id,
			@Parameter(description = "Id del servicio adicional a quitar", example = "3") @PathVariable Long servicioId) {
		return service.quitarServicio(id, servicioId);
	}

	@Operation(summary = "Confirmar una reserva", description = "PENDING → CONFIRMED. Cualquier otra transición responde 409 RN-09." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva confirmada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_RESERVA))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN09))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PostMapping("/{id}/confirmar")
	public ReservaResponse confirmar(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id) {
		return service.confirmar(id);
	}

	@Operation(summary = "Completar una reserva", description = "CONFIRMED → COMPLETED. Cualquier otra transición responde 409 RN-09." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva completada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_RESERVA))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN09))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PostMapping("/{id}/completar")
	public ReservaResponse completar(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id) {
		return service.completar(id);
	}

	@Operation(summary = "Cancelar una reserva", description = "PENDING o CONFIRMED → CANCELLED (si no, 409 RN-09). Faltan 24 h o más: cargo 0 y las horas vuelven al consumo del mes. Faltan menos de 24 h y 2 h o más: cargo del 50 % del costoSala y las horas NO se devuelven. Faltan menos de 2 h o ya empezó: 409 RN-08 y no cambia nada." + ApiDoc.ROL_TODOS_RESERVA_PROPIA)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Reserva cancelada con el cargo que corresponda"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_RESERVA))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "RN-08", value = ApiDoc.E409_RN08),
							@ExampleObject(name = "RN-09", value = ApiDoc.E409_RN09) })) })
	@PreAuthorize(Permisos.RESERVA_PROPIA)
	@PostMapping("/{id}/cancelar")
	public ReservaResponse cancelar(@Parameter(description = "Id de la reserva", example = "1") @PathVariable Long id) {
		return service.cancelar(id);
	}

}
