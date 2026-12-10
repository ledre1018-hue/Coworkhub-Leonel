package com.coworkhub.business.service;

import java.util.List;


import com.coworkhub.presentation.dto.SedeRequest;
import com.coworkhub.presentation.dto.SedeResponse;

public interface SedeService {

	List<SedeResponse> listar();

	SedeResponse obtener(Long id);

	SedeResponse crear(SedeRequest request);

	SedeResponse actualizar(Long id, SedeRequest request);

	void eliminar(Long id);

}
