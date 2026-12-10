package com.coworkhub.business.costo;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Base de RN-07: horas x tarifa de la sala, sin horas incluidas ni descuento. */
@Component
@Qualifier(CalculadoraTarifaPlena.NOMBRE)
public class CalculadoraTarifaPlena implements CalculadoraCostoSala {

	public static final String NOMBRE = "tarifaPlena";

	@Override
	public BigDecimal calcular(SolicitudCosto solicitud) {
		return solicitud.tarifaHora().multiply(solicitud.horasReserva()).setScale(ESCALA, REDONDEO);
	}

}
