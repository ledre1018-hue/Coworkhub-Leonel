package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** PUT /api/miembros/{id}: solo se actualizan nombre, email y plan. */
public record MiembroUpdateRequest(
		@NotBlank(message = "El nombre completo es obligatorio") @Size(max = 150, message = "El nombre completo admite máximo 150 caracteres") String nombreCompleto,
		@NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email admite máximo 150 caracteres") String email,
		@NotNull(message = "El plan (planId) es obligatorio") Long planId) {
}
