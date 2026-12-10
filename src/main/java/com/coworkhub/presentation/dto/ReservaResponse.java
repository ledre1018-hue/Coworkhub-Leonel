package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

public record ReservaResponse(Long id, Long salaId, String salaNombre, Long miembroId, String miembroNombre,
		LocalDateTime inicio, LocalDateTime fin, Integer asistentes, BookingStatus estado, BigDecimal costoSala,
		BigDecimal costoServicios, BigDecimal costoTotal, BigDecimal cargoCancelacion,
		List<ReservaServicioResponse> servicios) {

	public static ReservaResponse desde(Booking b) {
		List<ReservaServicioResponse> servicios = b.getItems()
			.stream()
			.map(ReservaServicioResponse::desde)
			.sorted(Comparator.comparing(ReservaServicioResponse::servicioId))
			.toList();
		return new ReservaResponse(b.getId(), b.getRoom().getId(), b.getRoom().getName(), b.getMember().getId(),
				b.getMember().getFullName(), b.getStartTime(), b.getEndTime(), b.getAttendees(), b.getStatus(),
				b.getRoomCost(), b.getServicesCost(), b.getTotalCost(), b.getCancellationFee(), servicios);
	}

}
