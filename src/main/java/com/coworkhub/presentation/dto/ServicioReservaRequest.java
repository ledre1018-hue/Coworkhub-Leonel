package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Servicio adicional de una reserva: al crearla (lista servicios) o con POST /api/reservas/{id}/servicios. */
public record ServicioReservaRequest(
		@NotNull(message = "El servicio (servicioId) es obligatorio") Long servicioId,
		@NotNull(message = "La cantidad es obligatoria") @Positive(message = "La cantidad debe ser mayor que 0") Integer cantidad) {
}
