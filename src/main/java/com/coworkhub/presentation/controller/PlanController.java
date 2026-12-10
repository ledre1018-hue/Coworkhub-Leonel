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

import com.coworkhub.business.service.PlanService;
import com.coworkhub.presentation.dto.PlanRequest;
import com.coworkhub.presentation.dto.PlanResponse;

@RestController
@RequestMapping("/api/planes")
public class PlanController {

	private final PlanService service;

	public PlanController(PlanService service) {
		this.service = service;
	}

	@GetMapping
	public List<PlanResponse> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public PlanResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<PlanResponse> crear(@Valid @RequestBody PlanRequest request) {
		PlanResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/planes/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public PlanResponse actualizar(@PathVariable Long id, @Valid @RequestBody PlanRequest request) {
		return service.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
