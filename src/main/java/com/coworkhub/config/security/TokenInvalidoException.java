package com.coworkhub.config.security;

/** El JWT no se pudo aceptar: mal formado, mal firmado, alterado o vencido. */
public class TokenInvalidoException extends RuntimeException {

	public TokenInvalidoException(String mensaje) {
		super(mensaje);
	}

}
