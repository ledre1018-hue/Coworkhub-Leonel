package com.coworkhub.business.service;

import java.util.List;


import com.coworkhub.presentation.dto.PlanRequest;
import com.coworkhub.presentation.dto.PlanResponse;

public interface PlanService {

	List<PlanResponse> listar();

	PlanResponse obtener(Long id);

	PlanResponse crear(PlanRequest request);

	PlanResponse actualizar(Long id, PlanRequest request);

	void eliminar(Long id);

}
