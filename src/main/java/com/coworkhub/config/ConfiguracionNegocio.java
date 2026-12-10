package com.coworkhub.config;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Parametros de negocio leidos de application.properties.
 */
@Component
public class ConfiguracionNegocio {

	private final int minAdvanceHours;

	public ConfiguracionNegocio(@Value("${coworkhub.min-advance-hours}") int minAdvanceHours) {
		this.minAdvanceHours = minAdvanceHours;
	}

	@PostConstruct
	void validar() {
		if (minAdvanceHours < 1) {
			throw new IllegalStateException(
					"coworkhub.min-advance-hours debe ser mayor o igual a 1, pero es " + minAdvanceHours);
		}
	}

	/** Anticipacion minima, en horas, con la que se puede crear una reserva (RN-03). */
	public int getMinAdvanceHours() {
		return minAdvanceHours;
	}

}
