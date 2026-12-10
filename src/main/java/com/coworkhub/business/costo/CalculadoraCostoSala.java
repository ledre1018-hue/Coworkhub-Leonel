package com.coworkhub.business.costo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface CalculadoraCostoSala {

	int ESCALA = 2;
	RoundingMode REDONDEO = RoundingMode.HALF_UP;

	/** Costo de sala con escala 2 y redondeo HALF_UP. */
	BigDecimal calcular(SolicitudCosto solicitud);

}
