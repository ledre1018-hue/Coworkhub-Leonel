package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import com.coworkhub.persistence.entity.AdditionalService;

public record ServicioAdicionalResponse(Long id, String nombre, BigDecimal precioUnitario) {

	public static ServicioAdicionalResponse desde(AdditionalService s) {
		return new ServicioAdicionalResponse(s.getId(), s.getName(), s.getUnitPrice());
	}

}
