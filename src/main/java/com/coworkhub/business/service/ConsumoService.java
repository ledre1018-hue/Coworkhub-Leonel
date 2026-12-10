package com.coworkhub.business.service;

import java.time.YearMonth;

import com.coworkhub.presentation.dto.ConsumoResponse;

public interface ConsumoService {

	/** RF-07: consumo del miembro en el mes, con las mismas reglas del costo (RN-07). */
	ConsumoResponse consumoMensual(Long miembroId, YearMonth mes);

}
