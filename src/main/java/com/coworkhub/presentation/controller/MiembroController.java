package com.coworkhub.presentation.controller;

import java.net.URI;
import java.time.YearMonth;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.ConsumoService;
import com.coworkhub.business.service.MiembroService;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ConsumoResponse;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.MiembroRequest;
import com.coworkhub.presentation.dto.MiembroResponse;
import com.coworkhub.presentation.dto.MiembroUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/miembros")
@Tag(name = "Miembros", description = "Registro y gestión de miembros, y su consumo mensual (RF-02, RF-07)")
public class MiembroController {

	private final MiembroService service;
	private final ConsumoService consumoService;

	public MiembroController(MiembroService service, ConsumoService consumoService) {
		this.service = service;
		this.consumoService = consumoService;
	}

	@Operation(summary = "Listar miembros", description = "Lista los miembros. Filtros opcionales: nombre (búsqueda parcial sin distinguir mayúsculas) y estado." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de miembros"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@GetMapping
	public List<MiembroResponse> listar(
			@Parameter(description = "Parte del nombre completo (opcional)", example = "gómez") @RequestParam(required = false) String nombre,
			@Parameter(description = "Estado del miembro (opcional)", example = "SUSPENDED") @RequestParam(required = false) MemberStatus estado) {
		return service.listar(nombre, estado);
	}

	@Operation(summary = "Obtener un miembro", description = "Devuelve el miembro con el id indicado, sin la contraseña. Un MEMBER solo puede ver el suyo (si no, 403)." + ApiDoc.ROL_MIEMBRO_PROPIO)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Miembro encontrado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_MIEMBRO))) })
	@PreAuthorize(Permisos.MIEMBRO_PROPIO)
	@GetMapping("/{id}")
	public MiembroResponse obtener(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Registrar un miembro", description = "Registra el miembro en estado ACTIVE junto con su cuenta de usuario (rol MEMBER, contraseña con BCrypt). Documento, email y usuario son únicos (409 RN-11)." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Miembro y cuenta creados"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_PLAN))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_MIEMBRO))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PostMapping
	public ResponseEntity<MiembroResponse> registrar(@Valid @RequestBody MiembroRequest request) {
		MiembroResponse creado = service.registrar(request);
		return ResponseEntity.created(URI.create("/api/miembros/" + creado.id())).body(creado);
	}

	@Operation(summary = "Consumo mensual de un miembro", description = "Horas incluidas del plan, horas consumidas y en exceso, totales cobrados por salas y servicios, cargos por cancelación y cantidad de reservas del mes, con las mismas reglas del costo (RN-07). Las canceladas con cargo siguen contando sus horas." + ApiDoc.ROL_MIEMBRO_PROPIO)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Consumo del mes"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_MES))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_MIEMBRO))) })
	@PreAuthorize(Permisos.MIEMBRO_PROPIO)
	@GetMapping("/{id}/consumo")
	public ConsumoResponse consumo(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id,
			@Parameter(description = "Mes en formato yyyy-MM", example = "2030-06", schema = @Schema(type = "string", pattern = "^\\d{4}-\\d{2}$"))
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
		return consumoService.consumoMensual(id, mes);
	}

	@Operation(summary = "Actualizar un miembro", description = "Actualiza nombre, email y plan. El email es único (409 RN-11)." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Miembro actualizado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = {
							@ExampleObject(name = "miembro", value = ApiDoc.E404_MIEMBRO),
							@ExampleObject(name = "plan", value = ApiDoc.E404_PLAN) })),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_MIEMBRO))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PutMapping("/{id}")
	public MiembroResponse actualizar(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id, @Valid @RequestBody MiembroUpdateRequest request) {
		return service.actualizar(id, request);
	}

	@Operation(summary = "Suspender un miembro", description = "Cambia el estado del miembro a SUSPENDED; un miembro suspendido no puede reservar (RN-05)." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Miembro suspendido"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_MIEMBRO))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PatchMapping("/{id}/suspender")
	public MiembroResponse suspender(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id) {
		return service.suspender(id);
	}

	@Operation(summary = "Activar un miembro", description = "Cambia el estado del miembro a ACTIVE." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Miembro activado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_MIEMBRO))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@PatchMapping("/{id}/activar")
	public MiembroResponse activar(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id) {
		return service.activar(id);
	}

	@Operation(summary = "Eliminar un miembro", description = "Elimina el miembro y su cuenta. Si tiene reservas responde 409 RN-12." + ApiDoc.ROL_ADMIN_RECEPCION)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Eliminado, sin cuerpo"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_MIEMBRO))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN12_MIEMBRO))) })
	@PreAuthorize(Permisos.ADMIN_O_RECEPCION)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@Parameter(description = "Id del miembro", example = "1") @PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
