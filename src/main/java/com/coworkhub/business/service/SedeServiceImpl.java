package com.coworkhub.business.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.SedeRequest;
import com.coworkhub.presentation.dto.SedeResponse;

@Service
@Transactional(readOnly = true)
public class SedeServiceImpl implements SedeService {

	private final LocationRepository locationRepository;
	private final RoomRepository roomRepository;

	public SedeServiceImpl(LocationRepository locationRepository, RoomRepository roomRepository) {
		this.locationRepository = locationRepository;
		this.roomRepository = roomRepository;
	}

	@Override
	public List<SedeResponse> listar() {
		return locationRepository.findAll().stream().map(SedeResponse::desde).toList();
	}

	@Override
	public SedeResponse obtener(Long id) {
		return SedeResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public SedeResponse crear(SedeRequest request) {
		Location location = new Location();
		copiar(request, location);
		return SedeResponse.desde(locationRepository.save(location));
	}

	@Override
	@Transactional
	public SedeResponse actualizar(Long id, SedeRequest request) {
		Location location = buscar(id);
		copiar(request, location);
		return SedeResponse.desde(location);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		Location location = buscar(id);
		long salas = roomRepository.countByLocationId(id);
		if (salas > 0) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO,
					"No se puede eliminar la sede '" + location.getName() + "' porque tiene " + salas + " sala(s)");
		}
		locationRepository.delete(location);
	}

	private Location buscar(Long id) {
		return locationRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("La sede", id));
	}

	private void copiar(SedeRequest request, Location location) {
		location.setName(request.nombre().trim());
		location.setCity(request.ciudad().trim());
		location.setAddress(request.direccion().trim());
		location.setOpeningTime(request.horaApertura());
		location.setClosingTime(request.horaCierre());
	}

}
