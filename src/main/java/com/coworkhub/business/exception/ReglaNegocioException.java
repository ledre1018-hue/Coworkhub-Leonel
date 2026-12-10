package com.coworkhub.business.exception;

/** Violacion de una regla de negocio (RN-xx): se responde 409 con el codigo de la regla. */
public class ReglaNegocioException extends RuntimeException {

	public static final String RN_01_TRASLAPE = "RN-01";
	public static final String RN_02_DURACION = "RN-02";
	public static final String RN_03_HORARIO = "RN-03";
	public static final String RN_04_SALA = "RN-04";
	public static final String RN_05_MIEMBRO_ACTIVO = "RN-05";
	public static final String RN_06_MAX_RESERVAS = "RN-06";
	public static final String RN_08_CANCELACION_TARDIA = "RN-08";
	public static final String RN_09_TRANSICION = "RN-09";
	public static final String RN_10_SERVICIOS = "RN-10";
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
