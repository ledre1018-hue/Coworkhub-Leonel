package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Equipment;

public record EquipamientoResponse(Long id, String nombre) {

	public static EquipamientoResponse desde(Equipment e) {
		return new EquipamientoResponse(e.getId(), e.getName());
	}

}
