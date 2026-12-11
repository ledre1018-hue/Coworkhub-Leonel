package com.coworkhub.presentation.exception;

import java.time.Clock;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.business.exception.SolicitudInvalidaException;
import com.coworkhub.config.security.RespuestaErrorSeguridad;
import com.coworkhub.presentation.dto.ErrorResponse;

/**
 * Unico manejador de errores: toda respuesta de error tiene el cuerpo {"error", "codigo", "timestamp"}.
 * Extiende ResponseEntityExceptionHandler para que las excepciones propias de Spring MVC (JSON mal formado,
 * parametros invalidos, rutas inexistentes, metodo no permitido...) conserven su estado HTTP y usen el mismo cuerpo.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	public static final String VALIDACION = "VALIDACION";
	public static final String NO_ENCONTRADO = "NO_ENCONTRADO";
	public static final String METODO_NO_PERMITIDO = "METODO_NO_PERMITIDO";
	public static final String SOLICITUD_INVALIDA = "SOLICITUD_INVALIDA";
	public static final String ERROR_INTERNO = "ERROR_INTERNO";

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private final Clock clock;

	public GlobalExceptionHandler(Clock clock) {
		this.clock = clock;
	}

	// ---- Excepciones de negocio ----

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Object> noEncontrado(RecursoNoEncontradoException ex) {
		return responder(HttpStatus.NOT_FOUND, ex.getMessage(), NO_ENCONTRADO);
	}

	@ExceptionHandler(ReglaNegocioException.class)
	public ResponseEntity<Object> reglaNegocio(ReglaNegocioException ex) {
		return responder(HttpStatus.CONFLICT, ex.getMessage(), ex.getCodigo());
	}

	/** Credenciales invalidas en POST /auth/login. */
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<Object> noAutenticado(AuthenticationException ex) {
		return responder(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos",
				RespuestaErrorSeguridad.NO_AUTENTICADO);
	}

	/** AccessDeniedException de @PreAuthorize (RN-13): 403 con el mismo cuerpo y codigo que el AccessDeniedHandler. */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<Object> accesoDenegado(AccessDeniedException ex) {
		return responder(HttpStatus.FORBIDDEN, RespuestaErrorSeguridad.MENSAJE_SIN_PERMISO,
				RespuestaErrorSeguridad.ACCESO_DENEGADO);
	}

	@ExceptionHandler(SolicitudInvalidaException.class)
	public ResponseEntity<Object> solicitudInvalida(SolicitudInvalidaException ex) {
		return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), VALIDACION);
	}

	/**
	 * El unico lock pesimista es el de la sala al crear una reserva (RN-01). Si la espera se agota u ocurre un
	 * interbloqueo, otra solicitud esta reservando esa sala: 409 RN-01, nunca 500.
	 */
	@ExceptionHandler({ PessimisticLockingFailureException.class, jakarta.persistence.PessimisticLockException.class,
			jakarta.persistence.LockTimeoutException.class })
	public ResponseEntity<Object> bloqueo(Exception ex) {
		log.warn("Conflicto de bloqueo al reservar", ex);
		return responder(HttpStatus.CONFLICT,
				"La sala está siendo reservada por otra solicitud en este momento; intenta de nuevo",
				ReglaNegocioException.RN_01_TRASLAPE);
	}

	/** Red de seguridad si la base de datos rechaza algo que el servicio no detecto (p. ej. carrera de duplicados). */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Object> integridad(DataIntegrityViolationException ex) {
		ConstraintViolationException cve = buscarCausa(ex, ConstraintViolationException.class);
		ConstraintViolationException.ConstraintKind kind = cve != null ? cve.getKind() : null;
		if (kind == ConstraintViolationException.ConstraintKind.UNIQUE) {
			return responder(HttpStatus.CONFLICT, "El registro ya existe: viola una restricción de unicidad",
					ReglaNegocioException.RN_11_UNICO);
		}
		if (kind == ConstraintViolationException.ConstraintKind.FOREIGN_KEY) {
			return responder(HttpStatus.CONFLICT, "El registro está en uso por otros datos y no se puede modificar",
					ReglaNegocioException.RN_12_EN_USO);
		}
		log.warn("Violacion de integridad de datos", ex);
		return responder(HttpStatus.BAD_REQUEST, "Los datos enviados no cumplen las restricciones de la base de datos",
				VALIDACION);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Object> noPrevisto(Exception ex) {
		log.error("Error no previsto", ex);
		return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error interno inesperado", ERROR_INTERNO);
	}

	// ---- Excepciones de Spring MVC: mensaje legible en espanol ----

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		String mensaje = ex.getBindingResult()
			.getAllErrors()
			.stream()
			.map(e -> e.getDefaultMessage())
			.distinct()
			.sorted()
			.collect(Collectors.joining("; "));
		return responder(HttpStatus.BAD_REQUEST, mensaje, VALIDACION);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode statusCode, WebRequest request) {
		HttpStatus status = HttpStatus.resolve(statusCode.value());
		if (status == null) {
			status = HttpStatus.INTERNAL_SERVER_ERROR;
		}
		if (status.is5xxServerError()) {
			log.error("Error interno en Spring MVC", ex);
		}
		ResponseEntity<Object> respuesta = responder(status, mensaje(ex, status), codigo(status));
		return ResponseEntity.status(status).headers(sinContentType(headers)).body(respuesta.getBody());
	}

	private String mensaje(Exception ex, HttpStatus status) {
		return switch (ex) {
			case HttpMessageNotReadableException e ->
				"El cuerpo de la petición no es un JSON válido o tiene valores con formato incorrecto";
			case TypeMismatchException e -> "El parámetro '" + e.getPropertyName() + "' tiene un valor inválido: '"
					+ e.getValue() + "'";
			case MissingServletRequestParameterException e ->
				"Falta el parámetro obligatorio '" + e.getParameterName() + "'";
			case MissingPathVariableException e -> "Falta el valor de '" + e.getVariableName() + "' en la ruta";
			case HandlerMethodValidationException e -> "Los parámetros de la petición no son válidos";
			case NoResourceFoundException e -> "La ruta /" + e.getResourcePath() + " no existe";
			case HttpRequestMethodNotSupportedException e ->
				"El método " + e.getMethod() + " no está permitido en esta ruta";
			default -> status.is5xxServerError() ? "Ocurrió un error interno inesperado"
					: "La petición no es válida (" + status.value() + ")";
		};
	}

	private String codigo(HttpStatus status) {
		return switch (status) {
			case BAD_REQUEST -> VALIDACION;
			case NOT_FOUND -> NO_ENCONTRADO;
			case METHOD_NOT_ALLOWED -> METODO_NO_PERMITIDO;
			default -> status.is5xxServerError() ? ERROR_INTERNO : SOLICITUD_INVALIDA;
		};
	}

	// ---- Utilidades ----

	private ResponseEntity<Object> responder(HttpStatus status, String mensaje, String codigo) {
		return ResponseEntity.status(status).body(ErrorResponse.de(mensaje, codigo, clock));
	}

	private static HttpHeaders sinContentType(HttpHeaders headers) {
		HttpHeaders copia = new HttpHeaders();
		if (headers != null) {
			copia.putAll(headers);
		}
		copia.remove(HttpHeaders.CONTENT_TYPE);
		return copia;
	}

	private static <T extends Throwable> T buscarCausa(Throwable ex, Class<T> tipo) {
		for (Throwable t = ex; t != null; t = t.getCause()) {
			if (tipo.isInstance(t)) {
				return tipo.cast(t);
			}
		}
		return null;
	}

}
