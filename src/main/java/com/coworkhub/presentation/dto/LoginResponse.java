package com.coworkhub.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT emitido al iniciar sesión")
public record LoginResponse(
		@Schema(description = "JWT firmado con HS256; enviarlo en Authorization: Bearer <token>", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbmEiLCJyb2wiOiJNRU1CRVIiLCJtaWVtYnJvSWQiOjF9.firma") String token,
		@Schema(description = "Tipo de token", example = "Bearer") String tipo,
		@Schema(description = "Segundos de vigencia del token", example = "3600") long expiraEn) {
}
