package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import com.coworkhub.persistence.entity.AdditionalService;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Servicio adicional que se puede agregar a una reserva")
public record ServicioAdicionalResponse(
		@Schema(description = "Id del servicio", example = "1") Long id,
		@Schema(description = "Nombre", example = "Café") String nombre,
		@Schema(description = "Precio unitario vigente", example = "5000.00") BigDecimal precioUnitario) {

	public static ServicioAdicionalResponse desde(AdditionalService s) {
		return new ServicioAdicionalResponse(s.getId(), s.getName(), s.getUnitPrice());
	}

}
