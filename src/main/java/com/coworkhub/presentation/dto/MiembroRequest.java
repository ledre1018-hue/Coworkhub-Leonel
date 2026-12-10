package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

/** Registro de un miembro junto con su cuenta de usuario (rol MEMBER). */
@Schema(description = "Registro de un miembro y su cuenta de usuario (rol MEMBER, contraseña guardada con BCrypt)")
public record MiembroRequest(
		@Schema(description = "Documento de identidad, único (RN-11)", example = "1099999999", maxLength = 20)
		@NotBlank(message = "El documento es obligatorio") @Size(max = 20, message = "El documento admite máximo 20 caracteres") String documento,
		@Schema(description = "Nombre completo", example = "Marta Díaz", maxLength = 150)
		@NotBlank(message = "El nombre completo es obligatorio") @Size(max = 150, message = "El nombre completo admite máximo 150 caracteres") String nombreCompleto,
		@Schema(description = "Email, único (RN-11)", example = "marta.diaz@example.com", maxLength = 150)
		@NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") @Size(max = 150, message = "El email admite máximo 150 caracteres") String email,
		@Schema(description = "Id del plan de membresía", example = "2")
		@NotNull(message = "El plan (planId) es obligatorio") Long planId,
		@Schema(description = "Usuario para iniciar sesión, único (RN-11)", example = "marta", maxLength = 50)
		@NotBlank(message = "El usuario es obligatorio") @Size(max = 50, message = "El usuario admite máximo 50 caracteres") String username,
		@Schema(description = "Contraseña en texto plano; se guarda con BCrypt y nunca se devuelve", example = "marta123", accessMode = Schema.AccessMode.WRITE_ONLY)
		@NotBlank(message = "La contraseña es obligatoria") String password) {
}
