package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Role;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Usuario autenticado, según su token")
public record PerfilResponse(
		@Schema(description = "Usuario", example = "ana") String usuario,
		@Schema(description = "Rol", example = "MEMBER") Role rol,
		@Schema(description = "Id del miembro vinculado; null para ADMIN o RECEPTIONIST sin miembro", example = "1", nullable = true) Long miembroId) {
}
