package com.coworkhub.business.service;

import java.util.List;

import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.presentation.dto.MiembroRequest;
import com.coworkhub.presentation.dto.MiembroResponse;
import com.coworkhub.presentation.dto.MiembroUpdateRequest;

public interface MiembroService {

	/** Filtros opcionales: nombre (parcial, sin distinguir mayusculas) y estado. */
	List<MiembroResponse> listar(String nombre, MemberStatus estado);

	MiembroResponse obtener(Long id);

	/** Registra el miembro (ACTIVE) y su cuenta (rol MEMBER, clave BCrypt). */
	MiembroResponse registrar(MiembroRequest request);

	MiembroResponse actualizar(Long id, MiembroUpdateRequest request);

	MiembroResponse suspender(Long id);

	MiembroResponse activar(Long id);

	void eliminar(Long id);

}
