package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;

/** Nunca incluye la contraseña: de la cuenta solo se expone el username. */
public record MiembroResponse(Long id, String documento, String nombreCompleto, String email, MemberStatus estado,
		Long planId, String planNombre, String username) {

	public static MiembroResponse desde(Member m) {
		String username = m.getUserAccount() != null ? m.getUserAccount().getUsername() : null;
		return new MiembroResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(), m.getStatus(),
				m.getPlan().getId(), m.getPlan().getName(), username);
	}

}
