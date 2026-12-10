package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.coworkhub.persistence.entity.RoomType;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

/** activa es opcional: si no se envia, al crear queda true y al actualizar conserva su valor. */
@Schema(description = "Datos para crear o actualizar una sala")
public record SalaRequest(
		@Schema(description = "Nombre, único dentro de su sede (RN-11)", example = "Sala Caribe", maxLength = 100)
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@Schema(description = "Tipo de sala", example = "MEETING_ROOM")
		@NotNull(message = "El tipo es obligatorio (MEETING_ROOM, PRIVATE_OFFICE o DESK)") RoomType tipo,
		@Schema(description = "Capacidad máxima de asistentes", example = "6", minimum = "1")
		@NotNull(message = "La capacidad es obligatoria") @Positive(message = "La capacidad debe ser mayor que 0") Integer capacidad,
		@Schema(description = "Tarifa por hora", example = "40000.00", minimum = "0", exclusiveMinimum = true)
		@NotNull(message = "La tarifa por hora es obligatoria") @Positive(message = "La tarifa por hora debe ser mayor que 0") @Digits(integer = 10, fraction = 2, message = "La tarifa por hora admite máximo 10 enteros y 2 decimales") BigDecimal tarifaHora,
		@Schema(description = "Si la sala está activa. Opcional: al crear es true por defecto y al actualizar conserva su valor", example = "true", nullable = true)
		Boolean activa,
		@Schema(description = "Id de la sede a la que pertenece", example = "1")
		@NotNull(message = "La sede (sedeId) es obligatoria") Long sedeId,
		@ArraySchema(arraySchema = @Schema(description = "Ids de los equipamientos de la sala (opcional)", example = "[1, 3]"), schema = @Schema(type = "integer", format = "int64"))
		Set<@NotNull(message = "equipamientoIds no puede contener valores nulos") Long> equipamientoIds) {
}
