package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Equipment;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Equipamiento que puede tener una sala")
public record EquipamientoResponse(
		@Schema(description = "Id del equipamiento", example = "1") Long id,
		@Schema(description = "Nombre", example = "Proyector") String nombre) {

	public static EquipamientoResponse desde(Equipment e) {
		return new EquipamientoResponse(e.getId(), e.getName());
	}

}
