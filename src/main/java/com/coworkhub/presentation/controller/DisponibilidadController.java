package com.coworkhub.presentation.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.DisponibilidadService;
import com.coworkhub.presentation.dto.SalaResponse;

@RestController
@RequestMapping("/api/disponibilidad")
public class DisponibilidadController {

	private final DisponibilidadService service;

	public DisponibilidadController(DisponibilidadService service) {
		this.service = service;
	}

	/** Ej.: ?sedeId=1&fecha=2030-06-04&horaInicio=10:00&horaFin=12:00&capacidadMinima=4&equipamientoIds=1,3 */
	@GetMapping
	public List<SalaResponse> buscar(@RequestParam Long sedeId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam @DateTimeFormat(pattern = "HH:mm", fallbackPatterns = "HH:mm:ss") LocalTime horaInicio,
			@RequestParam @DateTimeFormat(pattern = "HH:mm", fallbackPatterns = "HH:mm:ss") LocalTime horaFin,
			@RequestParam(required = false) Integer capacidadMinima,
			@RequestParam(required = false) List<Long> equipamientoIds) {
		return service.buscar(sedeId, fecha, horaInicio, horaFin, capacidadMinima, equipamientoIds);
	}

}
