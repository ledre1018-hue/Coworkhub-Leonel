package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Reserva con sus costos (RN-07) y servicios")
public record ReservaResponse(
		@Schema(description = "Id de la reserva", example = "16") Long id,
		@Schema(description = "Id de la sala", example = "1") Long salaId,
		@Schema(description = "Nombre de la sala", example = "Sala Andes") String salaNombre,
		@Schema(description = "Id del miembro", example = "1") Long miembroId,
		@Schema(description = "Nombre del miembro", example = "Ana Gómez") String miembroNombre,
		@Schema(description = "Inicio", type = "string", format = "date-time", example = "2030-06-04T10:00:00") LocalDateTime inicio,
		@Schema(description = "Fin", type = "string", format = "date-time", example = "2030-06-04T12:00:00") LocalDateTime fin,
		@Schema(description = "Asistentes", example = "4") Integer asistentes,
		@Schema(description = "Estado", example = "PENDING") BookingStatus estado,
		@Schema(description = "Horas en exceso del plan x tarifa x (1 - descuento/100); las horas incluidas del mes son gratis", example = "40000.00") BigDecimal costoSala,
		@Schema(description = "Suma de cantidad x precio aplicado de los servicios", example = "65000.00") BigDecimal costoServicios,
		@Schema(description = "costoSala + costoServicios", example = "105000.00") BigDecimal costoTotal,
		@Schema(description = "Cargo por cancelación: 0 con 24 h o más de anticipación, 50 % del costoSala con menos de 24 h", example = "0.00") BigDecimal cargoCancelacion,
		@Schema(description = "Servicios adicionales de la reserva") List<ReservaServicioResponse> servicios) {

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
