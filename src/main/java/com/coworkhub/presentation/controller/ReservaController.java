package com.coworkhub.presentation.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.ReservaService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.ReservaRequest;
import com.coworkhub.presentation.dto.ReservaResponse;
import com.coworkhub.presentation.dto.ServicioReservaRequest;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

	private final ReservaService service;

	public ReservaController(ReservaService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request) {
		ReservaResponse creada = service.crear(request);
		return ResponseEntity.created(URI.create("/api/reservas/" + creada.id())).body(creada);
	}

	@GetMapping("/{id}")
	public ReservaResponse obtener(@PathVariable Long id) {
		return service.obtener(id);
	}

	/** Exactamente un filtro: ?miembroId= | ?salaId=&fecha= | ?estado= */
	@GetMapping
	public List<ReservaResponse> listar(@RequestParam(required = false) Long miembroId,
			@RequestParam(required = false) Long salaId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(required = false) BookingStatus estado) {
		return service.listar(miembroId, salaId, fecha, estado);
	}

	@PostMapping("/{id}/servicios")
	public ReservaResponse agregarServicio(@PathVariable Long id, @Valid @RequestBody ServicioReservaRequest request) {
		return service.agregarServicio(id, request);
	}

	@DeleteMapping("/{id}/servicios/{servicioId}")
	public ReservaResponse quitarServicio(@PathVariable Long id, @PathVariable Long servicioId) {
		return service.quitarServicio(id, servicioId);
	}

	@PostMapping("/{id}/confirmar")
	public ReservaResponse confirmar(@PathVariable Long id) {
		return service.confirmar(id);
	}

	@PostMapping("/{id}/completar")
	public ReservaResponse completar(@PathVariable Long id) {
		return service.completar(id);
	}

	@PostMapping("/{id}/cancelar")
	public ReservaResponse cancelar(@PathVariable Long id) {
		return service.cancelar(id);
	}

}
