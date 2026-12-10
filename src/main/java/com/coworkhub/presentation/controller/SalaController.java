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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.SalaService;
import com.coworkhub.presentation.dto.SalaRequest;
import com.coworkhub.presentation.dto.SalaResponse;

@RestController
@RequestMapping("/api/salas")
public class SalaController {

	private final SalaService service;

	public SalaController(SalaService service) {
		this.service = service;
	}

	@GetMapping
	public List<SalaResponse> listar(@RequestParam(required = false) Long sedeId) {
		return service.listar(sedeId);
	}

	@GetMapping("/{id}")
	public SalaResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<SalaResponse> crear(@Valid @RequestBody SalaRequest request) {
		SalaResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/salas/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public SalaResponse actualizar(@PathVariable Long id, @Valid @RequestBody SalaRequest request) {
		return service.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
