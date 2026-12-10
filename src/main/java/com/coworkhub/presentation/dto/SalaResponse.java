package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;

public record SalaResponse(Long id, String nombre, RoomType tipo, Integer capacidad, BigDecimal tarifaHora,
		boolean activa, Long sedeId, String sedeNombre, List<EquipamientoResponse> equipamientos) {

	public static SalaResponse desde(Room r) {
		List<EquipamientoResponse> equipamientos = r.getEquipment()
			.stream()
			.map(EquipamientoResponse::desde)
			.sorted(Comparator.comparing(EquipamientoResponse::id))
			.toList();
		return new SalaResponse(r.getId(), r.getName(), r.getType(), r.getCapacity(), r.getHourlyRate(), r.isActive(),
				r.getLocation().getId(), r.getLocation().getName(), equipamientos);
	}

}
