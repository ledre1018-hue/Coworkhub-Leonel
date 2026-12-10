package com.coworkhub.presentation.dto;

/** Cuerpo unico de error: timestamp en UTC, ISO-8601 (ej. 2030-06-03T13:00:00Z). */
public record ErrorResponse(String error, String codigo, String timestamp) {
}
