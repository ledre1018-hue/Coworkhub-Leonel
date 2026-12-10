package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

/**
 * GET /api/miembros/{id}/consumo?mes=yyyy-MM.
 *
 * @param horasConsumidas horas de las reservas del mes PENDING, CONFIRMED o COMPLETED, mas las canceladas con cargo
 * @param horasExceso horas consumidas por encima de las incluidas en el plan
 * @param totalSalas suma de costoSala de las reservas no canceladas del mes
 * @param totalServicios suma de costoServicios de las reservas no canceladas del mes
 * @param cargosCancelacion suma de cargoCancelacion de las reservas canceladas del mes
 * @param cantidadReservas reservas del mes que cuentan para el consumo (las mismas de horasConsumidas)
 */
public record ConsumoResponse(Long miembroId, String mes, Integer horasIncluidas, BigDecimal horasConsumidas,
		BigDecimal horasExceso, BigDecimal totalSalas, BigDecimal totalServicios, BigDecimal cargosCancelacion,
		long cantidadReservas) {
}
