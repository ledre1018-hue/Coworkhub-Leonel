package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.entity.RoomType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sala con su sede y su equipamiento")
public record SalaResponse(
		@Schema(description = "Id de la sala", example = "1") Long id,
		@Schema(description = "Nombre", example = "Sala Andes") String nombre,
		@Schema(description = "Tipo de sala", example = "MEETING_ROOM") RoomType tipo,
		@Schema(description = "Capacidad máxima", example = "10") Integer capacidad,
		@Schema(description = "Tarifa por hora", example = "50000.00") BigDecimal tarifaHora,
		@Schema(description = "Si la sala está activa", example = "true") boolean activa,
		@Schema(description = "Id de la sede", example = "1") Long sedeId,
		@Schema(description = "Nombre de la sede", example = "CoWorkHub Centro") String sedeNombre,
		@Schema(description = "Equipamiento de la sala") List<EquipamientoResponse> equipamientos) {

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
