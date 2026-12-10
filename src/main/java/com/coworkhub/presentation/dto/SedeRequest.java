package com.coworkhub.presentation.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear o actualizar una sede")
public record SedeRequest(
		@Schema(description = "Nombre de la sede", example = "CoWorkHub Sur", maxLength = 100)
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@Schema(description = "Ciudad", example = "Cali", maxLength = 100)
		@NotBlank(message = "La ciudad es obligatoria") @Size(max = 100, message = "La ciudad admite máximo 100 caracteres") String ciudad,
		@Schema(description = "Dirección", example = "Calle 5 # 38-25", maxLength = 200)
		@NotBlank(message = "La dirección es obligatoria") @Size(max = 200, message = "La dirección admite máximo 200 caracteres") String direccion,
		@Schema(description = "Hora de apertura (HH:mm)", type = "string", example = "07:00")
		@NotNull(message = "La hora de apertura es obligatoria") LocalTime horaApertura,
		@Schema(description = "Hora de cierre (HH:mm)", type = "string", example = "21:00")
		@NotNull(message = "La hora de cierre es obligatoria") LocalTime horaCierre) {
}
