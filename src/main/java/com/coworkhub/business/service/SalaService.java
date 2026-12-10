package com.coworkhub.business.service;

import java.util.List;


import com.coworkhub.presentation.dto.SalaRequest;
import com.coworkhub.presentation.dto.SalaResponse;

public interface SalaService {

	/** sedeId es opcional: si es null lista todas las salas. */
	List<SalaResponse> listar(Long sedeId);

	SalaResponse obtener(Long id);

	SalaResponse crear(SalaRequest request);

	SalaResponse actualizar(Long id, SalaRequest request);

	void eliminar(Long id);

}
