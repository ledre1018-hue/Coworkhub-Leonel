package com.coworkhub.business.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.Equipment;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.SalaRequest;
import com.coworkhub.presentation.dto.SalaResponse;

@Service
@Transactional(readOnly = true)
public class SalaServiceImpl implements SalaService {

	private final RoomRepository roomRepository;
	private final LocationRepository locationRepository;
	private final EquipmentRepository equipmentRepository;
	private final BookingRepository bookingRepository;

	public SalaServiceImpl(RoomRepository roomRepository, LocationRepository locationRepository,
			EquipmentRepository equipmentRepository, BookingRepository bookingRepository) {
		this.roomRepository = roomRepository;
		this.locationRepository = locationRepository;
		this.equipmentRepository = equipmentRepository;
		this.bookingRepository = bookingRepository;
	}

	@Override
	public List<SalaResponse> listar(Long sedeId) {
		List<Room> rooms;
		if (sedeId == null) {
			rooms = roomRepository.findAll();
		}
		else {
			buscarSede(sedeId);
			rooms = roomRepository.findByLocationId(sedeId);
		}
		return rooms.stream().map(SalaResponse::desde).toList();
	}

	@Override
	public SalaResponse obtener(Long id) {
		return SalaResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public SalaResponse crear(SalaRequest request) {
		String nombre = request.nombre().trim();
		Location location = buscarSede(request.sedeId());
		if (roomRepository.existsByNameAndLocationId(nombre, location.getId())) {
			throw duplicado(nombre, location);
		}
		Room room = new Room();
		room.setActive(request.activa() == null || request.activa());
		copiar(request, nombre, location, room);
		return SalaResponse.desde(roomRepository.save(room));
	}

	@Override
	@Transactional
	public SalaResponse actualizar(Long id, SalaRequest request) {
		Room room = buscar(id);
		String nombre = request.nombre().trim();
		Location location = buscarSede(request.sedeId());
		if (roomRepository.existsByNameAndLocationIdAndIdNot(nombre, location.getId(), id)) {
			throw duplicado(nombre, location);
		}
		if (request.activa() != null) {
			room.setActive(request.activa());
		}
		copiar(request, nombre, location, room);
		return SalaResponse.desde(room);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		Room room = buscar(id);
		long reservas = bookingRepository.countByRoomId(id);
		if (reservas > 0) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO,
					"No se puede eliminar la sala '" + room.getName() + "' porque tiene " + reservas + " reserva(s)");
		}
		roomRepository.delete(room);
	}

	private void copiar(SalaRequest request, String nombre, Location location, Room room) {
		room.setName(nombre);
		room.setType(request.tipo());
		room.setCapacity(request.capacidad());
		room.setHourlyRate(request.tarifaHora());
		room.setLocation(location);
		room.setEquipment(buscarEquipamientos(request.equipamientoIds()));
	}

	private Set<Equipment> buscarEquipamientos(Set<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return new HashSet<>();
		}
		List<Equipment> encontrados = equipmentRepository.findAllById(ids);
		if (encontrados.size() != ids.size()) {
			Set<Long> faltantes = new TreeSet<>(ids);
			encontrados.forEach(e -> faltantes.remove(e.getId()));
			throw new RecursoNoEncontradoException("No existen los equipamientos con id " + faltantes);
		}
		return new HashSet<>(encontrados);
	}

	private Room buscar(Long id) {
		return roomRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("La sala", id));
	}

	private Location buscarSede(Long sedeId) {
		return locationRepository.findById(sedeId)
			.orElseThrow(() -> RecursoNoEncontradoException.de("La sede", sedeId));
	}

	private ReglaNegocioException duplicado(String nombre, Location location) {
		return new ReglaNegocioException(ReglaNegocioException.RN_11_UNICO,
				"Ya existe una sala con el nombre '" + nombre + "' en la sede '" + location.getName() + "'");
	}

}
