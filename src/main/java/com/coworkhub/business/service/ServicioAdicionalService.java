package com.coworkhub.business.service;

import java.util.List;


import com.coworkhub.presentation.dto.ServicioAdicionalRequest;
import com.coworkhub.presentation.dto.ServicioAdicionalResponse;

public interface ServicioAdicionalService {

	List<ServicioAdicionalResponse> listar();

	ServicioAdicionalResponse obtener(Long id);

	ServicioAdicionalResponse crear(ServicioAdicionalRequest request);

	ServicioAdicionalResponse actualizar(Long id, ServicioAdicionalRequest request);

	void eliminar(Long id);

}
