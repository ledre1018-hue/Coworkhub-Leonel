package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear o actualizar un servicio adicional")
public record ServicioAdicionalRequest(
		@Schema(description = "Nombre único del servicio (RN-11)", example = "Almuerzo", maxLength = 100)
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@Schema(description = "Precio unitario vigente", example = "18000.00", minimum = "0", exclusiveMinimum = true)
		@NotNull(message = "El precio unitario es obligatorio") @Positive(message = "El precio unitario debe ser mayor que 0") @Digits(integer = 10, fraction = 2, message = "El precio unitario admite máximo 10 enteros y 2 decimales") BigDecimal precioUnitario) {
}
