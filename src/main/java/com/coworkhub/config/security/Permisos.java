package com.coworkhub.config.security;

/**
 * Expresiones de @PreAuthorize (RN-13), en un solo lugar. ADMIN y RECEPTIONIST pueden todo lo de su rol; un MEMBER solo
 * sobre lo suyo, comprobado por el bean {@code acceso} ({@link ControlAcceso}).
 */
public final class Permisos {

	public static final String ADMIN = "hasRole('ADMIN')";

	public static final String ADMIN_O_RECEPCION = "hasAnyRole('ADMIN', 'RECEPTIONIST')";

	/** Miembro {id}: personal o el MEMBER dueno. */
	public static final String MIEMBRO_PROPIO = ADMIN_O_RECEPCION + " or @acceso.esMiembro(#id)";

	/** Reserva {id}: personal o el MEMBER dueno (si la reserva no existe se deja pasar para responder 404). */
	public static final String RESERVA_PROPIA = ADMIN_O_RECEPCION + " or @acceso.esDuenoDeReserva(#id)";

	/** Crear reserva: personal, o un MEMBER solo con su propio miembroId. */
	public static final String CREAR_RESERVA_PROPIA = ADMIN_O_RECEPCION + " or @acceso.esMiembro(#request.miembroId())";

	/** Listar reservas: personal con cualquier filtro; un MEMBER solo con ?miembroId= propio. */
	public static final String LISTAR_RESERVAS = ADMIN_O_RECEPCION
			+ " or @acceso.puedeListarReservas(#miembroId, #salaId, #fecha, #estado)";

	private Permisos() {
	}

}
