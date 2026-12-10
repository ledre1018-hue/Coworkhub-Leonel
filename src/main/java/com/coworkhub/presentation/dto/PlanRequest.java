package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** descuentoExcedente es un porcentaje de 0 a 100 (20.00 = 20 %). */
public record PlanRequest(
		@NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre admite máximo 100 caracteres") String nombre,
		@NotNull(message = "Las horas incluidas por mes son obligatorias") @PositiveOrZero(message = "Las horas incluidas por mes no pueden ser negativas") Integer horasIncluidasMes,
		@NotNull(message = "El descuento por excedente es obligatorio") @DecimalMin(value = "0", message = "El descuento por excedente debe estar entre 0 y 100") @DecimalMax(value = "100", message = "El descuento por excedente debe estar entre 0 y 100") @Digits(integer = 3, fraction = 2, message = "El descuento por excedente admite máximo 2 decimales") BigDecimal descuentoExcedente,
		@NotNull(message = "El máximo de reservas activas es obligatorio") @Positive(message = "El máximo de reservas activas debe ser mayor que 0") Integer maxReservasActivas) {
}
