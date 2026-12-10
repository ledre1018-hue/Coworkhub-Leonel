package com.coworkhub.business.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Collection;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

/**
 * Que cuenta como consumo del mes (compartido por el costo de la reserva y por GET /api/miembros/{id}/consumo).
 */
final class ReglasConsumo {

	private static final BigDecimal SESENTA = BigDecimal.valueOf(60);

	private ReglasConsumo() {
	}

	/** Duracion de la reserva en horas, escala 2 (1.50 = 1 h 30 min). */
	static BigDecimal horas(Booking b) {
		long minutos = Duration.between(b.getStartTime(), b.getEndTime()).toMinutes();
		return BigDecimal.valueOf(minutos).divide(SESENTA, 2, RoundingMode.HALF_UP);
	}

	/** La reserva sigue vigente y se cobra: PENDING, CONFIRMED o COMPLETED. */
	static boolean vigente(Booking b) {
		return b.getStatus() != BookingStatus.CANCELLED;
	}

	/**
	 * Consume horas del plan: las vigentes y las canceladas con cargo (menos de 24 h). Las canceladas con 24 h o mas
	 * de anticipacion devuelven sus horas.
	 */
	static boolean consumeHoras(Booking b) {
		return vigente(b) || b.isLateCancellation();
	}

	static BigDecimal horasConsumidas(Collection<Booking> reservasDelMes) {
		return reservasDelMes.stream()
			.filter(ReglasConsumo::consumeHoras)
			.map(ReglasConsumo::horas)
			.reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
	}

}
