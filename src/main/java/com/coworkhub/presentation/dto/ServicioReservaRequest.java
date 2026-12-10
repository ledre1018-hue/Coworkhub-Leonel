package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import io.swagger.v3.oas.annotations.media.Schema;

/** Servicio adicional de una reserva: al crearla (lista servicios) o con POST /api/reservas/{id}/servicios. */
@Schema(description = "Servicio adicional y cantidad para una reserva")
public record ServicioReservaRequest(
		@Schema(description = "Id del servicio adicional", example = "1")
		@NotNull(message = "El servicio (servicioId) es obligatorio") Long servicioId,
		@Schema(description = "Cantidad (si el servicio ya está en la reserva, se suma)", example = "3", minimum = "1")
		@NotNull(message = "La cantidad es obligatoria") @Positive(message = "La cantidad debe ser mayor que 0") Integer cantidad) {
}
