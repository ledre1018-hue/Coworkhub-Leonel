package com.coworkhub.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

	/**
	 * Reloj inyectable: usar este bean en lugar de LocalDateTime.now() para poder fijar la hora en tests.
	 */
	@Bean
	public Clock clock() {
		return Clock.systemDefaultZone();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
