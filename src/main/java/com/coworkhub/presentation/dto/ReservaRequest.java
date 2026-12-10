package com.coworkhub.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * POST /api/reservas. Mientras no hay seguridad el miembro viaja en el cuerpo; en la fase de seguridad un MEMBER
 * quedara limitado a su propio miembroId.
 */
@Schema(description = "Datos para crear una reserva (queda en estado PENDING)")
public record ReservaRequest(
		@Schema(description = "Id de la sala", example = "1")
		@NotNull(message = "La sala (salaId) es obligatoria") Long salaId,
		@Schema(description = "Id del miembro que reserva (un MEMBER solo podrá usar el suyo)", example = "1")
		@NotNull(message = "El miembro (miembroId) es obligatorio") Long miembroId,
		@Schema(description = "Inicio (fecha y hora local)", type = "string", format = "date-time", example = "2030-06-04T10:00:00")
		@NotNull(message = "El inicio es obligatorio (formato yyyy-MM-ddTHH:mm)") LocalDateTime inicio,
		@Schema(description = "Fin, el mismo día; duración de 30 min a 8 h en múltiplos de 30 min (RN-02)", type = "string", format = "date-time", example = "2030-06-04T12:00:00")
		@NotNull(message = "El fin es obligatorio (formato yyyy-MM-ddTHH:mm)") LocalDateTime fin,
		@Schema(description = "Número de asistentes, hasta la capacidad de la sala (RN-04)", example = "4", minimum = "1")
		@NotNull(message = "Los asistentes son obligatorios") @Positive(message = "Los asistentes deben ser mayor que 0") Integer asistentes,
		@Schema(description = "Servicios adicionales (opcional)")
		List<@Valid @NotNull(message = "servicios no puede contener valores nulos") ServicioReservaRequest> servicios) {
}
