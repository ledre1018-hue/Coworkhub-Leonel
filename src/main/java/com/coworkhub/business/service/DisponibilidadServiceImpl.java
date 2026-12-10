package com.coworkhub.business.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.SolicitudInvalidaException;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.SalaResponse;

@Service
@Transactional(readOnly = true)
public class DisponibilidadServiceImpl implements DisponibilidadService {

	private final RoomRepository roomRepository;
	private final LocationRepository locationRepository;

	public DisponibilidadServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository) {
		this.roomRepository = roomRepository;
		this.locationRepository = locationRepository;
	}

	@Override
	public List<SalaResponse> buscar(Long sedeId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
			Integer capacidadMinima, List<Long> equipamientoIds) {
		if (!horaFin.isAfter(horaInicio)) {
			throw new SolicitudInvalidaException("horaFin debe ser posterior a horaInicio");
		}
		if (capacidadMinima != null && capacidadMinima < 1) {
			throw new SolicitudInvalidaException("capacidadMinima debe ser mayor que 0");
		}
		if (!locationRepository.existsById(sedeId)) {
			throw RecursoNoEncontradoException.de("La sede", sedeId);
		}
		Set<Long> requeridos = equipamientoIds == null ? Set.of() : Set.copyOf(equipamientoIds);
		// Una sola consulta: libres + activas + capacidad, con sede y equipamiento ya cargados.
		List<Room> libres = roomRepository.findDisponibles(sedeId, fecha.atTime(horaInicio), fecha.atTime(horaFin),
				capacidadMinima == null ? 1 : capacidadMinima);
		return libres.stream()
			.filter(r -> idsDe(r.getEquipment()).containsAll(requeridos))
			.map(SalaResponse::desde)
			.toList();
	}

	private static Set<Long> idsDe(Set<Equipment> equipment) {
		return equipment.stream().map(Equipment::getId).collect(Collectors.toSet());
	}

}
