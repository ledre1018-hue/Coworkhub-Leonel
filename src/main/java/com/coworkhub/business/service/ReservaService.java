package com.coworkhub.business.service;

import java.time.LocalDate;
import java.util.List;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.ReservaRequest;
import com.coworkhub.presentation.dto.ReservaResponse;
import com.coworkhub.presentation.dto.ServicioReservaRequest;

public interface ReservaService {

	/** RF-05: crea la reserva en PENDING validando RN-01 a RN-06 y calculando costos (RN-07). */
	ReservaResponse crear(ReservaRequest request);

	ReservaResponse obtener(Long id);

	/** Exactamente un filtro: miembroId | salaId + fecha | estado. Cualquier otra combinacion es 400. */
	List<ReservaResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado);

	/** RN-10: solo PENDING. Si el servicio ya esta en la reserva, suma la cantidad. */
	ReservaResponse agregarServicio(Long id, ServicioReservaRequest request);

	/** RN-10: solo PENDING. */
	ReservaResponse quitarServicio(Long id, Long servicioId);

	/** RN-09: PENDING -> CONFIRMED. */
	ReservaResponse confirmar(Long id);

	/** RN-09: CONFIRMED -> COMPLETED. */
	ReservaResponse completar(Long id);

	/** RN-09 y RN-08: PENDING/CONFIRMED -> CANCELLED con el cargo que corresponda. */
	ReservaResponse cancelar(Long id);

}
