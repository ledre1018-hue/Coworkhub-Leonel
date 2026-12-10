package com.coworkhub.presentation.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.ServicioAdicionalService;
import com.coworkhub.presentation.dto.ServicioAdicionalRequest;
import com.coworkhub.presentation.dto.ServicioAdicionalResponse;

@RestController
@RequestMapping("/api/servicios-adicionales")
public class ServicioAdicionalController {

	private final ServicioAdicionalService service;

	public ServicioAdicionalController(ServicioAdicionalService service) {
		this.service = service;
	}

	@GetMapping
	public List<ServicioAdicionalResponse> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public ServicioAdicionalResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<ServicioAdicionalResponse> crear(@Valid @RequestBody ServicioAdicionalRequest request) {
		ServicioAdicionalResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/servicios-adicionales/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public ServicioAdicionalResponse actualizar(@PathVariable Long id, @Valid @RequestBody ServicioAdicionalRequest request) {
		return service.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
