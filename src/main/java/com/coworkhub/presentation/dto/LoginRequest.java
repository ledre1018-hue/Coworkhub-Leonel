package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales para iniciar sesión")
public record LoginRequest(
		@Schema(description = "Usuario", example = "ana")
		@NotBlank(message = "El usuario es obligatorio") String username,
		@Schema(description = "Contraseña", example = "ana123", accessMode = Schema.AccessMode.WRITE_ONLY)
		@NotBlank(message = "La contraseña es obligatoria") String password) {
}
