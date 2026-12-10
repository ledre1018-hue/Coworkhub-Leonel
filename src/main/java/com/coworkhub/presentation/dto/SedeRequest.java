package com.coworkhub.presentation.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SedeRequest(
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@NotBlank(message = "La ciudad es obligatoria") @Size(max = 100, message = "La ciudad admite máximo 100 caracteres") String ciudad,
		@NotBlank(message = "La dirección es obligatoria") @Size(max = 200, message = "La dirección admite máximo 200 caracteres") String direccion,
		@NotNull(message = "La hora de apertura es obligatoria") LocalTime horaApertura,
		@NotNull(message = "La hora de cierre es obligatoria") LocalTime horaCierre) {
}
