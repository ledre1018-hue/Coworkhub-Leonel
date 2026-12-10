package com.coworkhub.business.exception;

/** Combinacion de parametros invalida que no detecta jakarta.validation: se responde 400 "VALIDACION". */
public class SolicitudInvalidaException extends RuntimeException {

	public SolicitudInvalidaException(String mensaje) {
		super(mensaje);
	}

}
