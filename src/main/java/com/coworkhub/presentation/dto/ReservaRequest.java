package com.coworkhub.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * POST /api/reservas. Mientras no hay seguridad el miembro viaja en el cuerpo; en la fase de seguridad un MEMBER
 * quedara limitado a su propio miembroId.
 */
public record ReservaRequest(
		@NotNull(message = "La sala (salaId) es obligatoria") Long salaId,
		@NotNull(message = "El miembro (miembroId) es obligatorio") Long miembroId,
		@NotNull(message = "El inicio es obligatorio (formato yyyy-MM-ddTHH:mm)") LocalDateTime inicio,
		@NotNull(message = "El fin es obligatorio (formato yyyy-MM-ddTHH:mm)") LocalDateTime fin,
		@NotNull(message = "Los asistentes son obligatorios") @Positive(message = "Los asistentes deben ser mayor que 0") Integer asistentes,
		List<@Valid @NotNull(message = "servicios no puede contener valores nulos") ServicioReservaRequest> servicios) {
}
