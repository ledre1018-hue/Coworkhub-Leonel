package com.coworkhub.config.security;

import java.time.LocalDate;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.repository.BookingRepository;

/** Comprobaciones de dueno del recurso que usan las expresiones de {@link Permisos} como {@code @acceso}. */
@Component("acceso")
public class ControlAcceso {

	private final BookingRepository bookingRepository;

	public ControlAcceso(BookingRepository bookingRepository) {
		this.bookingRepository = bookingRepository;
	}

	/** El usuario autenticado es el miembro {@code miembroId}. */
	public boolean esMiembro(Long miembroId) {
		Long propio = miembroIdActual();
		return propio != null && propio.equals(miembroId);
	}

	/** La reserva es del miembro autenticado. Si no existe devuelve true para que el servicio responda 404. */
	public boolean esDuenoDeReserva(Long reservaId) {
		Long propio = miembroIdActual();
		return propio != null && bookingRepository.findMemberIdById(reservaId).map(propio::equals).orElse(true);
	}

	/**
	 * Un MEMBER solo lista con ?miembroId= propio. Si no manda ningun filtro se deja pasar para que el servicio responda
	 * 400 por la combinacion invalida.
	 */
	public boolean puedeListarReservas(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado) {
		if (salaId != null || fecha != null || estado != null) {
			return false;
		}
		return miembroId == null || esMiembro(miembroId);
	}

	private static Long miembroIdActual() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado usuario) {
			return usuario.miembroId();
		}
		return null;
	}

}
