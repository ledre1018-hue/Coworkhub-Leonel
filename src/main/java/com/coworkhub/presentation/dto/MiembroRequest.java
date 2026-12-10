package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Registro de un miembro junto con su cuenta de usuario (rol MEMBER). */
public record MiembroRequest(
		@NotBlank(message = "El documento es obligatorio") @Size(max = 20, message = "El documento admite máximo 20 caracteres") String documento,
		@NotBlank(message = "El nombre completo es obligatorio") @Size(max = 150, message = "El nombre completo admite máximo 150 caracteres") String nombreCompleto,
		@NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email admite máximo 150 caracteres") String email,
		@NotNull(message = "El plan (planId) es obligatorio") Long planId,
		@NotBlank(message = "El usuario es obligatorio") @Size(max = 50, message = "El usuario admite máximo 50 caracteres") String username,
		@NotBlank(message = "La contraseña es obligatoria") String password) {
}
