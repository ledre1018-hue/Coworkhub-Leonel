package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.coworkhub.persistence.entity.BookingItem;

/** precioAplicado es el precio vigente cuando se agrego: no cambia si despues cambia el precio del servicio. */
public record ReservaServicioResponse(Long servicioId, String nombre, Integer cantidad, BigDecimal precioAplicado,
		BigDecimal subtotal) {

	public static ReservaServicioResponse desde(BookingItem i) {
		BigDecimal subtotal = i.getAppliedUnitPrice()
			.multiply(BigDecimal.valueOf(i.getQuantity()))
			.setScale(2, RoundingMode.HALF_UP);
		return new ReservaServicioResponse(i.getAdditionalService().getId(), i.getAdditionalService().getName(),
				i.getQuantity(), i.getAppliedUnitPrice(), subtotal);
	}

}
