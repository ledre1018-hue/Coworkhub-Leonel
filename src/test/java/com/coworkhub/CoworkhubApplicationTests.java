package com.coworkhub;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.coworkhub.config.ConfiguracionNegocio;

@SpringBootTest
class CoworkhubApplicationTests {

	private final ApplicationContext context;

	@Autowired
	CoworkhubApplicationTests(ApplicationContext context) {
		this.context = context;
	}

	@Test
	void contextLoadsYExistenLosBeans() {
		assertThat(context.getBean(Clock.class)).isNotNull();
		assertThat(context.getBean(PasswordEncoder.class)).isNotNull();
		assertThat(context.getBean(ConfiguracionNegocio.class).getMinAdvanceHours()).isEqualTo(1);
	}

	@Test
	void passwordEncoderBCryptCodificaYVerifica() {
		PasswordEncoder encoder = context.getBean(PasswordEncoder.class);
		String hash = encoder.encode("secreto123");

		assertThat(hash).isNotEqualTo("secreto123").startsWith("$2");
		assertThat(encoder.matches("secreto123", hash)).isTrue();
		assertThat(encoder.matches("otra", hash)).isFalse();
	}

}
