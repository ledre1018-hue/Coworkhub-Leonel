package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import com.coworkhub.persistence.entity.MembershipPlan;

public record PlanResponse(Long id, String nombre, Integer horasIncluidasMes, BigDecimal descuentoExcedente,
		Integer maxReservasActivas) {

	public static PlanResponse desde(MembershipPlan p) {
		return new PlanResponse(p.getId(), p.getName(), p.getIncludedHoursPerMonth(), p.getOverageDiscount(),
				p.getMaxActiveBookings());
	}

}
