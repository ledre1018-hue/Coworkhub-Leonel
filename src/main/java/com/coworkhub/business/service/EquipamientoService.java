package com.coworkhub.business.service;

import java.util.List;


import com.coworkhub.presentation.dto.EquipamientoRequest;
import com.coworkhub.presentation.dto.EquipamientoResponse;

public interface EquipamientoService {

	List<EquipamientoResponse> listar();

	EquipamientoResponse obtener(Long id);

	EquipamientoResponse crear(EquipamientoRequest request);

	EquipamientoResponse actualizar(Long id, EquipamientoRequest request);

	void eliminar(Long id);

}
