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

import com.coworkhub.business.service.SedeService;
import com.coworkhub.presentation.dto.SedeRequest;
import com.coworkhub.presentation.dto.SedeResponse;

@RestController
@RequestMapping("/api/sedes")
public class SedeController {

	private final SedeService service;

	public SedeController(SedeService service) {
		this.service = service;
	}

	@GetMapping
	public List<SedeResponse> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public SedeResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<SedeResponse> crear(@Valid @RequestBody SedeRequest request) {
		SedeResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/sedes/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public SedeResponse actualizar(@PathVariable Long id, @Valid @RequestBody SedeRequest request) {
		return service.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
