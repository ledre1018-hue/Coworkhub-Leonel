package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.coworkhub.persistence.entity.RoomType;

/** activa es opcional: si no se envia, al crear queda true y al actualizar conserva su valor. */
public record SalaRequest(
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@NotNull(message = "El tipo es obligatorio (MEETING_ROOM, PRIVATE_OFFICE o DESK)") RoomType tipo,
		@NotNull(message = "La capacidad es obligatoria") @Positive(message = "La capacidad debe ser mayor que 0") Integer capacidad,
		@NotNull(message = "La tarifa por hora es obligatoria") @Positive(message = "La tarifa por hora debe ser mayor que 0") @Digits(integer = 10, fraction = 2, message = "La tarifa por hora admite máximo 10 enteros y 2 decimales") BigDecimal tarifaHora,
		Boolean activa,
		@NotNull(message = "La sede (sedeId) es obligatoria") Long sedeId,
		Set<@NotNull(message = "equipamientoIds no puede contener valores nulos") Long> equipamientoIds) {
}
