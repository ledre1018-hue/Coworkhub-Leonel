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

import com.coworkhub.business.service.EquipamientoService;
import com.coworkhub.presentation.dto.EquipamientoRequest;
import com.coworkhub.presentation.dto.EquipamientoResponse;

@RestController
@RequestMapping("/api/equipamientos")
public class EquipamientoController {

	private final EquipamientoService service;

	public EquipamientoController(EquipamientoService service) {
		this.service = service;
	}

	@GetMapping
	public List<EquipamientoResponse> listar() {
		return service.listar();
	}

	@GetMapping("/{id}")
	public EquipamientoResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<EquipamientoResponse> crear(@Valid @RequestBody EquipamientoRequest request) {
		EquipamientoResponse creado = service.crear(request);
		return ResponseEntity.created(URI.create("/api/equipamientos/" + creado.id())).body(creado);
	}

	@PutMapping("/{id}")
	public EquipamientoResponse actualizar(@PathVariable Long id, @Valid @RequestBody EquipamientoRequest request) {
		return service.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
