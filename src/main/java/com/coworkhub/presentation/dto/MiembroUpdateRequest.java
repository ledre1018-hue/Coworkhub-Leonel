package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

/** PUT /api/miembros/{id}: solo se actualizan nombre, email y plan. */
@Schema(description = "Actualización de un miembro: solo nombre, email y plan")
public record MiembroUpdateRequest(
		@Schema(description = "Nombre completo", example = "Marta Lucía Díaz", maxLength = 150)
		@NotBlank(message = "El nombre completo es obligatorio") @Size(max = 150, message = "El nombre completo admite máximo 150 caracteres") String nombreCompleto,
		@Schema(description = "Email, único (RN-11)", example = "marta.lucia@example.com", maxLength = 150)
		@NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email admite máximo 150 caracteres") String email,
		@Schema(description = "Id del nuevo plan", example = "3")
		@NotNull(message = "El plan (planId) es obligatorio") Long planId) {
}
