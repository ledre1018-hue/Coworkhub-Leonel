package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ServicioAdicionalRequest(
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@NotNull(message = "El precio unitario es obligatorio") @Positive(message = "El precio unitario debe ser mayor que 0") @Digits(integer = 10, fraction = 2, message = "El precio unitario admite máximo 10 enteros y 2 decimales") BigDecimal precioUnitario) {
}
