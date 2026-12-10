package com.coworkhub.business.costo;

import java.math.BigDecimal;

/**
 * Datos para calcular el costo de sala de una reserva.
 *
 * @param tarifaHora tarifa por hora de la sala
 * @param horasReserva duracion de la reserva en horas (multiplo de 0.5)
 * @param horasConsumidasMes horas que el miembro ya consumio ese mes, sin contar esta reserva
 * @param horasIncluidasMes horas gratis del plan por mes
 * @param descuentoExcedente porcentaje 0-100 de descuento sobre las horas en exceso
 */
public record SolicitudCosto(BigDecimal tarifaHora, BigDecimal horasReserva, BigDecimal horasConsumidasMes,
		int horasIncluidasMes, BigDecimal descuentoExcedente) {

	public SolicitudCosto conHoras(BigDecimal horas) {
		return new SolicitudCosto(tarifaHora, horas, horasConsumidasMes, horasIncluidasMes, descuentoExcedente);
	}

}
