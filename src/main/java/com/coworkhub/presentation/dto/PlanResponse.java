package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import com.coworkhub.persistence.entity.MembershipPlan;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Plan de membresía")
public record PlanResponse(
		@Schema(description = "Id del plan", example = "2") Long id,
		@Schema(description = "Nombre", example = "Profesional") String nombre,
		@Schema(description = "Horas gratis por mes", example = "40") Integer horasIncluidasMes,
		@Schema(description = "Descuento sobre horas en exceso, porcentaje 0-100", example = "10.00") BigDecimal descuentoExcedente,
		@Schema(description = "Máximo de reservas activas futuras", example = "5") Integer maxReservasActivas) {

	public static PlanResponse desde(MembershipPlan p) {
		return new PlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(), p.getOverageDiscount(),
				p.getMaxActiveBookings());
	}

}
