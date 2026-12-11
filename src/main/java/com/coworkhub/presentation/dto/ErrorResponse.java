package com.coworkhub.presentation.dto;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import io.swagger.v3.oas.annotations.media.Schema;

/** Cuerpo unico de error: timestamp en UTC, ISO-8601 (ej. 2030-06-03T13:00:00Z). */
@Schema(name = "ErrorResponse", description = "Cuerpo único de todas las respuestas de error",
		example = "{\"error\":\"La sala ya está reservada en ese horario\",\"codigo\":\"RN-01\",\"timestamp\":\"2030-06-03T13:00:00Z\"}")
public record ErrorResponse(
		@Schema(description = "Mensaje legible en español", example = "La sala ya está reservada en ese horario") String error,
		@Schema(description = "Regla violada (RN-01 a RN-12) o tipo de error (VALIDACION, NO_ENCONTRADO, ERROR_INTERNO...)", example = "RN-01") String codigo,
		@Schema(description = "Momento del error en UTC, formato ISO-8601", example = "2030-06-03T13:00:00Z") String timestamp) {

	/** Error con timestamp actual del Clock, en UTC y truncado a segundos. */
	public static ErrorResponse de(String error, String codigo, Clock clock) {
		return new ErrorResponse(error, codigo, Instant.now(clock).truncatedTo(ChronoUnit.SECONDS).toString());
	}

}
