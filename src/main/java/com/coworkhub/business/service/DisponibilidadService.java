package com.coworkhub.business.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.coworkhub.presentation.dto.SalaResponse;

public interface DisponibilidadService {

	/**
	 * RF-04: salas activas de la sede libres en [horaInicio, horaFin) de esa fecha, con capacidad minima y todos los
	 * equipamientos pedidos (ambos filtros opcionales).
	 */
	List<SalaResponse> buscar(Long sedeId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
			Integer capacidadMinima, List<Long> equipamientoIds);

}
