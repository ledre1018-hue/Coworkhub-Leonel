package com.coworkhub.presentation.dto;

import java.time.LocalTime;

import com.coworkhub.persistence.entity.Location;

public record SedeResponse(Long id, String nombre, String ciudad, String direccion, LocalTime horaApertura,
		LocalTime horaCierre) {

	public static SedeResponse desde(Location l) {
		return new SedeResponse(l.getId(), l.getName(), l.getCity(), l.getAddress(), l.getOpeningTime(),
				l.getClosingTime());
	}

}
