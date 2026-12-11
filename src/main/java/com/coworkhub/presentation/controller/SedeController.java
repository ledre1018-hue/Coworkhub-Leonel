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
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.SedeService;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.SedeRequest;
import com.coworkhub.presentation.dto.SedeResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/sedes")
@Tag(name = "Sedes", description = "Catálogo de sedes (RF-01)")
public class SedeController {

	private final SedeService service;

	public SedeController(SedeService service) {
		this.service = service;
	}

	@Operation(summary = "Listar las sedes", description = "Devuelve el listado de las sedes." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de las sedes"),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))) })
	@GetMapping
	public List<SedeResponse> listar() {
		return service.listar();
	}

	@Operation(summary = "Obtener una sede", description = "Devuelve la sede con el id indicado." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "La sede encontrada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))) })
	@GetMapping("/{id}")
	public SedeResponse obtener(@Parameter(description = "Id de la sede", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Crear la sede", description = "Crea la sede." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "La sede creada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))) })
	@PreAuthorize(Permisos.ADMIN)
	@PostMapping
	public ResponseEntity<SedeResponse> crear(@Valid @RequestBody SedeRequest request) {
		SedeResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/sedes/" + creado.id())).body(creado);
	}

	@Operation(summary = "Actualizar la sede", description = "Reemplaza los datos de la sede." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "La sede actualizada"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))) })
	@PreAuthorize(Permisos.ADMIN)
	@PutMapping("/{id}")
	public SedeResponse actualizar(@Parameter(description = "Id de la sede", example = "1") @PathVariable Long id, @Valid @RequestBody SedeRequest request) {
		return service.actualizar(id, request);
	}

	@Operation(summary = "Eliminar la sede", description = "Elimina la sede. Si tiene salas responde 409 RN-12." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Eliminado, sin cuerpo"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SEDE))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN12))) })
	@PreAuthorize(Permisos.ADMIN)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@Parameter(description = "Id de la sede", example = "1") @PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
