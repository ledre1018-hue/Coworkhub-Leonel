package com.coworkhub.presentation.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.DisponibilidadService;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.SalaResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/disponibilidad")
@Tag(name = "Disponibilidad", description = "Búsqueda de salas libres (RF-04)")
public class DisponibilidadController {

	private final DisponibilidadService service;

	public DisponibilidadController(DisponibilidadService service) {
		this.service = service;
	}

	/** Ej.: ?sedeId=1&fecha=2030-06-04&horaInicio=10:00&horaFin=12:00&capacidadMinima=4&equipamientoIds=1,3 */
	@Operation(summary = "Buscar salas disponibles", description = "Devuelve las salas ACTIVAS de la sede libres en [horaInicio, horaFin) de esa fecha: sin reservas PENDING o CONFIRMED que se crucen (una que termina justo cuando empieza la otra no cuenta). Filtros opcionales: capacidad mínima y equipamientos (la sala debe tener TODOS)." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Salas disponibles (puede ser una lista vacía)"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))) })
	@GetMapping
	public List<SalaResponse> buscar(
			@Parameter(description = "Id de la sede", example = "1", required = true) @RequestParam Long sedeId,
			@Parameter(description = "Fecha (yyyy-MM-dd)", example = "2030-06-04", required = true)
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@Parameter(description = "Hora de inicio (HH:mm)", example = "10:00", required = true, schema = @Schema(type = "string"))
			@RequestParam @DateTimeFormat(pattern = "HH:mm", fallbackPatterns = "HH:mm:ss") LocalTime horaInicio,
			@Parameter(description = "Hora de fin (HH:mm), posterior a horaInicio", example = "12:00", required = true, schema = @Schema(type = "string"))
			@RequestParam @DateTimeFormat(pattern = "HH:mm", fallbackPatterns = "HH:mm:ss") LocalTime horaFin,
			@Parameter(description = "Capacidad mínima (opcional)", example = "4") @RequestParam(required = false) Integer capacidadMinima,
			@Parameter(description = "Ids de equipamientos requeridos, separados por coma (opcional)", example = "1,3")
			@RequestParam(required = false) List<Long> equipamientoIds) {
		return service.buscar(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
	}

}
