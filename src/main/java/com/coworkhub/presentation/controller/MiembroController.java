package com.coworkhub.presentation.controller;

import java.net.URI;
import java.time.YearMonth;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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
import com.coworkhub.presentation.dto.ConsumoResponse;
import com.coworkhub.presentation.dto.MiembroRequest;
import com.coworkhub.presentation.dto.MiembroResponse;
import com.coworkhub.presentation.dto.MiembroUpdateRequest;

@RestController
@RequestMapping("/api/miembros")
public class MiembroController {

	private final MiembroService service;
	private final ConsumoService consumoService;

	public MiembroController(MiembroService service, ConsumoService consumoService) {
		this.service = service;
		this.consumoService = consumoService;
	}

	@GetMapping
	public List<MiembroResponse> listar(@RequestParam(required = false) String nombre,
			@RequestParam(required = false) MemberStatus estado) {
		return service.listar(nombre, estado);
	}

	@GetMapping("/{id}")
	public MiembroResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	@PostMapping
	public ResponseEntity<MiembroResponse> registrar(@Valid @RequestBody MiembroRequest request) {
		MiembroResponse creado = service.registrar(request);
		return ResponseEntity.created(URI.create("/api/miembros/" + creado.id())).body(creado);
	}

	/** RF-07: ?mes=yyyy-MM (ej. 2030-06). */
	@GetMapping("/{id}/consumo")
	public ConsumoResponse consumo(@PathVariable Long id,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
		return consumoService.consumoMensual(id, mes);
	}

	@PutMapping("/{id}")
	public MiembroResponse actualizar(@PathVariable Long id, @Valid @RequestBody MiembroUpdateRequest request) {
		return service.actualizar(id, request);
	}

	@PatchMapping("/{id}/suspender")
	public MiembroResponse suspender(@PathVariable Long id) {
		return service.suspender(id);
	}

	@PatchMapping("/{id}/activar")
	public MiembroResponse activar(@PathVariable Long id) {
		return service.activar(id);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		service.eliminar(id);
		return ResponseEntity.ok().build();
	}

}
