package com.coworkhub.business.costo;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * RN-07 (implementacion por defecto): las horas incluidas del plan en el mes son gratis; solo las horas en exceso se
 * cobran, a tarifa plena menos el descuento del plan: tarifa x horasExceso x (1 - descuento/100).
 */
@Component
@Primary
public class CalculadoraCostoConPlan implements CalculadoraCostoSala {

	private static final BigDecimal CIEN = BigDecimal.valueOf(100);

	private final CalculadoraCostoSala tarifaPlena;

	public CalculadoraCostoConPlan(@Qualifier(CalculadoraTarifaPlena.NOMBRE) CalculadoraCostoSala tarifaPlena) {
		this.tarifaPlena = tarifaPlena;
	}

	@Override
	public BigDecimal calcular(SolicitudCosto s) {
		BigDecimal horasExceso = horasExceso(s.horasReserva(), s.horasConsumidasMes(), s.horasIncluidasMes());
		BigDecimal factor = BigDecimal.ONE.subtract(s.descuentoExcedente().divide(CIEN));
		return tarifaPlena.calcular(s.conHoras(horasExceso)).multiply(factor).setScale(ESCALA, REDONDEO);
	}

	/** Parte de la reserva que queda por encima de las horas incluidas: entre 0 y horasReserva. */
	static BigDecimal horasExceso(BigDecimal horasReserva, BigDecimal consumidas, int incluidas) {
		BigDecimal exceso = consumidas.add(horasReserva).subtract(BigDecimal.valueOf(incluidas));
		return exceso.max(BigDecimal.ZERO).min(horasReserva);
	}

}
