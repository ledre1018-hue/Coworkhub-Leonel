package com.coworkhub.business.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingItemRepository;
import com.coworkhub.presentation.dto.ServicioAdicionalRequest;
import com.coworkhub.presentation.dto.ServicioAdicionalResponse;

@Service
@Transactional(readOnly = true)
public class ServicioAdicionalServiceImpl implements ServicioAdicionalService {

	private final AdditionalServiceRepository additionalServiceRepository;
	private final BookingItemRepository bookingItemRepository;

	public ServicioAdicionalServiceImpl(AdditionalServiceRepository additionalServiceRepository,
			BookingItemRepository bookingItemRepository) {
		this.additionalServiceRepository = additionalServiceRepository;
		this.bookingItemRepository = bookingItemRepository;
	}

	@Override
	public List<ServicioAdicionalResponse> listar() {
		return additionalServiceRepository.findAll().stream().map(ServicioAdicionalResponse::desde).toList();
	}

	@Override
	public ServicioAdicionalResponse obtener(Long id) {
		return ServicioAdicionalResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public ServicioAdicionalResponse crear(ServicioAdicionalRequest request) {
		String nombre = request.nombre().trim();
		if (additionalServiceRepository.existsByName(nombre)) {
			throw duplicado(nombre);
		}
		AdditionalService service = new AdditionalService();
		service.setName(nombre);
		service.setUnitPrice(request.precioUnitario());
		return ServicioAdicionalResponse.desde(additionalServiceRepository.save(service));
	}

	@Override
	@Transactional
	public ServicioAdicionalResponse actualizar(Long id, ServicioAdicionalRequest request) {
		AdditionalService service = buscar(id);
		String nombre = request.nombre().trim();
		if (additionalServiceRepository.existsByNameAndIdNot(nombre, id)) {
			throw duplicado(nombre);
		}
		service.setName(nombre);
		service.setUnitPrice(request.precioUnitario());
		return ServicioAdicionalResponse.desde(service);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		AdditionalService service = buscar(id);
		if (bookingItemRepository.existsByAdditionalServiceId(id)) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO, "No se puede eliminar el servicio '"
					+ service.getName() + "' porque se usó en una o más reservas");
		}
		additionalServiceRepository.delete(service);
	}

	private AdditionalService buscar(Long id) {
		return additionalServiceRepository.findById(id)
			.orElseThrow(() -> RecursoNoEncontradoException.de("El servicio adicional", id));
	}

	private ReglaNegocioException duplicado(String nombre) {
		return new ReglaNegocioException(ReglaNegocioException.RN_11_UNICO,
				"Ya existe un servicio adicional con el nombre '" + nombre + "'");
	}

}
