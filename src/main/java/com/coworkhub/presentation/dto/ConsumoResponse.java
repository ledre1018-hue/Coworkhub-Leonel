package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "Consumo mensual de un miembro (RF-07)")
public record ConsumoResponse(
		@Schema(description = "Id del miembro", example = "2") Long miembroId,
		@Schema(description = "Mes consultado (yyyy-MM)", example = "2030-06") String mes,
		@Schema(description = "Horas incluidas por mes en el plan", example = "0") Integer horasIncluidas,
		@Schema(description = "Horas de reservas PENDING, CONFIRMED o COMPLETED del mes, más las canceladas con cargo", example = "4.50") BigDecimal horasConsumidas,
		@Schema(description = "Horas consumidas por encima de las incluidas", example = "4.50") BigDecimal horasExceso,
		@Schema(description = "Suma del costoSala de las reservas no canceladas del mes", example = "175000.00") BigDecimal totalSalas,
		@Schema(description = "Suma del costoServicios de las reservas no canceladas del mes", example = "0.00") BigDecimal totalServicios,
		@Schema(description = "Suma de los cargos de las reservas canceladas del mes", example = "15000.00") BigDecimal cargosCancelacion,
		@Schema(description = "Reservas del mes que cuentan para el consumo", example = "3") long cantidadReservas) {
}
