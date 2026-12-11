package com.coworkhub.presentation.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.SalaService;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.SalaRequest;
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
@RequestMapping("/api/salas")
@Tag(name = "Salas", description = "Catálogo de salas con su sede y equipamiento (RF-01)")
public class SalaController {

	private final SalaService service;

	public SalaController(SalaService service) {
		this.service = service;
	}

	@Operation(summary = "Listar las salas", description = "Devuelve el listado de las salas. Con ?sedeId= devuelve solo las salas de esa sede." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de las salas"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))) })
	@GetMapping
	public List<SalaResponse> listar(@Parameter(description = "Id de la sede para filtrar (opcional)", example = "1") @RequestParam(required = false) Long sedeId) {
		return service.listar(sedeId);
	}

	@Operation(summary = "Obtener una sala", description = "Devuelve la sala con el id indicado." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "La sala encontrada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404))) })
	@GetMapping("/{id}")
	public SalaResponse obtener(@Parameter(description = "Id de la sala", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Crear la sala", description = "Crea la sala en su sede con los equipamientos de equipamientoIds. Si no se envía activa, queda activa. Si hay nombre repetido dentro de la misma sede responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "La sala creada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = "La sede o algún equipamiento no existe", content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_SALA))) })
	@PreAuthorize(Permisos.ADMIN)
	@PostMapping
	public ResponseEntity<SalaResponse> crear(@Valid @RequestBody SalaRequest request) {
		SalaResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/salas/" + creado.id())).body(creado);
	}

	@Operation(summary = "Actualizar la sala", description = "Reemplaza los datos de la sala. Si hay nombre repetido dentro de la misma sede responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "La sala actualizada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_SALA))) })
	@PreAuthorize(Permisos.ADMIN)
	@PutMapping("/{id}")
	public SalaResponse actualizar(@Parameter(description = "Id de la sala", example = "1") @PathVariable Long id, @Valid @RequestBody SalaRequest request) {
		return service.actualizar(id, request);
	}

	@Operation(summary = "Eliminar la sala", description = "Elimina la sala. Si tiene reservas (cualquiera) responde 409 RN-12." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Eliminado, sin cuerpo"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN12_SALA))) })
	@PreAuthorize(Permisos.ADMIN)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@Parameter(description = "Id de la sala", example = "1") @PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
