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

import com.coworkhub.business.service.ServicioAdicionalService;
import com.coworkhub.config.security.Permisos;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.ServicioAdicionalRequest;
import com.coworkhub.presentation.dto.ServicioAdicionalResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/servicios-adicionales")
@Tag(name = "Servicios adicionales", description = "Catálogo de servicios adicionales para las reservas (RF-01)")
public class ServicioAdicionalController {

	private final ServicioAdicionalService service;

	public ServicioAdicionalController(ServicioAdicionalService service) {
		this.service = service;
	}

	@Operation(summary = "Listar los servicios adicionales", description = "Devuelve el listado de los servicios adicionales." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Lista de los servicios adicionales"),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))) })
	@GetMapping
	public List<ServicioAdicionalResponse> listar() {
		return service.listar();
	}

	@Operation(summary = "Obtener un servicio adicional", description = "Devuelve el servicio adicional con el id indicado." + ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "El servicio adicional encontrado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SERVICIO))) })
	@GetMapping("/{id}")
	public ServicioAdicionalResponse obtener(@Parameter(description = "Id de el servicio adicional", example = "1") @PathVariable Long id) {
		return service.obtener(id);
	}

	@Operation(summary = "Crear el servicio adicional", description = "Crea el servicio adicional. Si hay nombre repetido responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "El servicio adicional creado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_SERVICIO))) })
	@PreAuthorize(Permisos.ADMIN)
	@PostMapping
	public ResponseEntity<ServicioAdicionalResponse> crear(@Valid @RequestBody ServicioAdicionalRequest request) {
		ServicioAdicionalResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/servicios-adicionales/" + creado.id())).body(creado);
	}

	@Operation(summary = "Actualizar el servicio adicional", description = "Reemplaza los datos de el servicio adicional. Si hay nombre repetido responde 409 RN-11." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "El servicio adicional actualizado"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SERVICIO))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN11_SERVICIO))) })
	@PreAuthorize(Permisos.ADMIN)
	@PutMapping("/{id}")
	public ServicioAdicionalResponse actualizar(@Parameter(description = "Id de el servicio adicional", example = "1") @PathVariable Long id, @Valid @RequestBody ServicioAdicionalRequest request) {
		return service.actualizar(id, request);
	}

	@Operation(summary = "Eliminar el servicio adicional", description = "Elimina el servicio adicional. Si se usó en alguna reserva responde 409 RN-12." + ApiDoc.ROL_ADMIN)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Eliminado, sin cuerpo"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_PARAMETRO))),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))),
			@ApiResponse(responseCode = "403", description = ApiDoc.D403, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E403))),
			@ApiResponse(responseCode = "404", description = ApiDoc.D404, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E404_SERVICIO))),
			@ApiResponse(responseCode = "409", description = ApiDoc.D409, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E409_RN12_SERVICIO))) })
	@PreAuthorize(Permisos.ADMIN)
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@Parameter(description = "Id de el servicio adicional", example = "1") @PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
