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

import com.coworkhub.business.service.PlanService;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.PlanRequest;
import com.coworkhub.presentation.dto.PlanResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/planes")
@Tag(name = "Planes", description = "Catálogo de planes de membresía (RF-01)")
public class PlanController {

	private final PlanService service;

	public PlanController(PlanService service) {
		this.service = service;
	}

	@Operation(summary = "Listar los planes", description = "Devuelve el listado de los planes." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de los planes"),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))) })
	@GetMapping
	public List<PlanResponse> listar() {
		return service.listar();
	}

	@Operation(summary = "Obtener un plan", description = "Devuelve el plan con el id indicado." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "El plan encontrado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_PLAN))) })
	@GetMapping("/{id}")
	public PlanResponse obtener(@Parameter(description = "Id de el plan", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Crear el plan", description = "Crea el plan. Si hay nombre repetido responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "El plan creado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11))) })
	@PreAuthorize(Permisos.ADMIN)
	@PostMapping
	public ResponseEntity<PlanResponse> crear(@Valid @RequestBody PlanRequest request) {
		PlanResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/planes/" + creado.id())).body(creado);
	}

	@Operation(summary = "Actualizar el plan", description = "Reemplaza los datos de el plan. Si hay nombre repetido responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "El plan actualizado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_PLAN))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11))) })
	@PreAuthorize(Permisos.ADMIN)
	@PutMapping("/{id}")
	public PlanResponse actualizar(@Parameter(description = "Id de el plan", example = "1") @PathVariable Long id, @Valid @RequestBody PlanRequest request) {
		return service.actualizar(id, request);
	}

	@Operation(summary = "Eliminar el plan", description = "Elimina el plan. Si tiene miembros responde 409 RN-12." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Eliminado, sin cuerpo"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_PLAN))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN12_PLAN))) })
	@PreAuthorize(Permisos.ADMIN)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@Parameter(description = "Id de el plan", example = "1") @PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
