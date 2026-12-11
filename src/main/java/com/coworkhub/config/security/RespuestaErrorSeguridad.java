package com.coworkhub.config.security;

import java.io.IOException;
import java.time.Clock;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.coworkhub.presentation.dto.ErrorResponse;

import tools.jackson.databind.json.JsonMapper;

/**
 * 401 (AuthenticationEntryPoint) y 403 (AccessDeniedHandler) de la cadena de filtros, con el cuerpo de error unico.
 * Los AccessDeniedException de @PreAuthorize los atiende el @RestControllerAdvice con el mismo cuerpo y codigo.
 */
@Component
public class RespuestaErrorSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

	public static final String NO_AUTENTICADO = "NO_AUTENTICADO";
	public static final String ACCESO_DENEGADO = "ACCESO_DENEGADO";
	public static final String MENSAJE_SIN_TOKEN = "Se requiere autenticación: envía el token en el encabezado Authorization: Bearer <token>";
	public static final String MENSAJE_SIN_PERMISO = "No tienes permiso para realizar esta operación";

	private final JsonMapper jsonMapper;
	private final Clock clock;

	public RespuestaErrorSeguridad(JsonMapper jsonMapper, Clock clock) {
		this.jsonMapper = jsonMapper;
		this.clock = clock;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		Object motivo = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_TOKEN);
		escribir(response, HttpStatus.UNAUTHORIZED, motivo != null ? motivo.toString() : MENSAJE_SIN_TOKEN,
				NO_AUTENTICADO);
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException accessDeniedException) throws IOException {
		escribir(response, HttpStatus.FORBIDDEN, MENSAJE_SIN_PERMISO, ACCESO_DENEGADO);
	}

	private void escribir(HttpServletResponse response, HttpStatus status, String mensaje, String codigo)
			throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		jsonMapper.writeValue(response.getOutputStream(), ErrorResponse.de(mensaje, codigo, clock));
	}

}
