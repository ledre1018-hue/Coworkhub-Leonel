package com.coworkhub.business.exception;

/** Violacion de una regla de negocio (RN-xx): se responde 409 con el codigo de la regla. */
public class ReglaNegocioException extends RuntimeException {

	public static final String RN_11_UNICO = "RN-11";
	public static final String RN_12_EN_USO = "RN-12";

	private final String codigo;

	public ReglaNegocioException(String codigo, String mensaje) {
		super(mensaje);
		this.codigo = codigo;
	}

	public String getCodigo() {
		return codigo;
	}

}
