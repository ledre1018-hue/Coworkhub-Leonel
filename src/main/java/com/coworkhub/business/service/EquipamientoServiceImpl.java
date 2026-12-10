package com.coworkhub.business.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.EquipamientoRequest;
import com.coworkhub.presentation.dto.EquipamientoResponse;

@Service
@Transactional(readOnly = true)
public class EquipamientoServiceImpl implements EquipamientoService {

	private final EquipmentRepository equipmentRepository;
	private final RoomRepository roomRepository;

	public EquipamientoServiceImpl(EquipmentRepository equipmentRepository, RoomRepository roomRepository) {
		this.equipmentRepository = equipmentRepository;
		this.roomRepository = roomRepository;
	}

	@Override
	public List<EquipamientoResponse> listar() {
		return equipmentRepository.findAll().stream().map(EquipamientoResponse::desde).toList();
	}

	@Override
	public EquipamientoResponse obtener(Long id) {
		return EquipamientoResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public EquipamientoResponse crear(EquipamientoRequest request) {
		String nombre = request.nombre().trim();
		if (equipmentRepository.existsByName(nombre)) {
			throw duplicado(nombre);
		}
		Equipment equipment = new Equipment();
		equipment.setName(nombre);
		return EquipamientoResponse.desde(equipmentRepository.save(equipment));
	}

	@Override
	@Transactional
	public EquipamientoResponse actualizar(Long id, EquipamientoRequest request) {
		Equipment equipment = buscar(id);
		String nombre = request.nombre().trim();
		if (equipmentRepository.existsByNameAndIdNot(nombre, id)) {
			throw duplicado(nombre);
		}
		equipment.setName(nombre);
		return EquipamientoResponse.desde(equipment);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		Equipment equipment = buscar(id);
		if (roomRepository.existsByEquipmentId(id)) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO, "No se puede eliminar el equipamiento '"
					+ equipment.getName() + "' porque está asignado a una o más salas");
		}
		equipmentRepository.delete(equipment);
	}

	private Equipment buscar(Long id) {
		return equipmentRepository.findById(id)
			.orElseThrow(() -> RecursoNoEncontradoException.de("El equipamiento", id));
	}

	private ReglaNegocioException duplicado(String nombre) {
		return new ReglaNegocioException(ReglaNegocioException.RN_11_UNICO,
				"Ya existe un equipamiento con el nombre '" + nombre + "'");
	}

}
