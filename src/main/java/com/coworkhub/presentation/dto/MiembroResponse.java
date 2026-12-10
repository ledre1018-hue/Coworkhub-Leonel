package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/** Nunca incluye la contraseña: de la cuenta solo se expone el username. */
@Schema(description = "Miembro con su plan; nunca incluye la contraseña")
public record MiembroResponse(
		@Schema(description = "Id del miembro", example = "1") Long id,
		@Schema(description = "Documento de identidad", example = "1012345678") String documento,
		@Schema(description = "Nombre completo", example = "Ana Gómez") String nombreCompleto,
		@Schema(description = "Email", example = "ana.gomez@example.com") String email,
		@Schema(description = "Estado del miembro", example = "ACTIVE") MemberStatus estado,
		@Schema(description = "Id del plan", example = "2") Long planId,
		@Schema(description = "Nombre del plan", example = "Profesional") String planNombre,
		@Schema(description = "Usuario de su cuenta; null si el miembro no tiene cuenta", example = "ana", nullable = true) String username) {

	public static MiembroResponse desde(Member m) {
		String username = m.getUserAccount() != null ? m.getUserAccount().getUsername() : null;
		return new MiembroResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(), m.getStatus(),
				m.getPlan().getId(), m.getPlan().getName(), username);
	}

}
