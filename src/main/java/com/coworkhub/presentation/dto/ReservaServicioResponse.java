package com.coworkhub.presentation.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.coworkhub.persistence.entity.BookingItem;

import io.swagger.v3.oas.annotations.media.Schema;

/** precioAplicado es el precio vigente cuando se agrego: no cambia si despues cambia el precio del servicio. */
@Schema(description = "Servicio adicional incluido en una reserva")
public record ReservaServicioResponse(
		@Schema(description = "Id del servicio", example = "1") Long servicioId,
		@Schema(description = "Nombre del servicio", example = "Café") String nombre,
		@Schema(description = "Cantidad", example = "3") Integer cantidad,
		@Schema(description = "Precio unitario vigente al agregarlo; no cambia aunque cambie el precio del servicio", example = "5000.00") BigDecimal precioAplicado,
		@Schema(description = "cantidad x precioAplicado", example = "15000.00") BigDecimal subtotal) {

	public static ReservaServicioResponse desde(BookingItem i) {
		BigDecimal subtotal = i.getAppliedUnitPrice()
			.multiply(BigDecimal.valueOf(i.getQuantity()))
			.setScale(2, RoundingMode.HALF_UP);
		return new ReservaServicioResponse(i.getAdditionalService().getId(), i.getAdditionalService().getName(),
				i.getQuantity(), i.getAppliedUnitPrice(), subtotal);
	}

}
