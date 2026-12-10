package com.coworkhub.presentation.dto;

import java.time.LocalTime;

import com.coworkhub.persistence.entity.Location;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sede de coworking")
public record SedeResponse(
		@Schema(description = "Id de la sede", example = "1") Long id,
		@Schema(description = "Nombre", example = "CoWorkHub Centro") String nombre,
		@Schema(description = "Ciudad", example = "Bogotá") String ciudad,
		@Schema(description = "Dirección", example = "Carrera 7 # 32-16") String direccion,
		@Schema(description = "Hora de apertura", type = "string", example = "07:00:00") LocalTime horaApertura,
		@Schema(description = "Hora de cierre", type = "string", example = "21:00:00") LocalTime horaCierre) {

	public static SedeResponse desde(Location l) {
		return new SedeResponse(l.getId(), l.getName(), l.getCity(), l.getAddress(), l.getOpeningTime(),
				l.getClosingTime());
	}

}
