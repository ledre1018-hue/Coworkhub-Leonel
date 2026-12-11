package com.coworkhub.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.coworkhub.presentation.AuthTestHelper.bearer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * RN-03 (anticipacion minima), RN-04 (sala activa y capacidad), RN-05 (miembro activo) y RN-06 (maximo de reservas
 * activas del plan) con un Clock fijo: lunes 2030-06-03 08:00. Las reservas de import.sql son relativas a hoy, asi que
 * a esa fecha ninguna es futura ni activa y cada test controla su propio estado.
 * Datos de import.sql: sala 2 Oficina 101 (capacidad 4, sede Centro 07:00-21:00), sala 6 Escritorio B1 (INACTIVA,
 * sede Norte 08:00-20:00), miembro 4 Diego Torres (ACTIVE, plan Basico con maximo 2 reservas activas).
 * Cada test hace rollback (@Transactional): las reservas creadas y la suspension no quedan en la base.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ReservasValidacionesTest.RelojFijo.class)
@Transactional
class ReservasValidacionesTest {

	private static final long SALA_OFICINA_101 = 2;
	private static final long SALA_INACTIVA = 6;
	private static final long DIEGO = 4;

	@TestConfiguration
	static class RelojFijo {

		@Bean
		@Primary
		Clock relojFijo() {
			ZoneId zona = ZoneId.systemDefault();
			return Clock.fixed(LocalDateTime.of(2030, 6, 3, 8, 0).atZone(zona).toInstant(), zona);
		}

	}

	@Autowired
	private MockMvc mvc;

	/** Token real del ADMIN, obtenido con POST /auth/login. */
	private String token;

	@BeforeEach
	void iniciarSesionComoAdmin() throws Exception {
		token = AuthTestHelper.token(mvc, AuthTestHelper.ADMIN);
	}

	@Test
	void rn03ReservaQueEmpiezaEnMenosDeUnaHoraResponde409() throws Exception {
		// Son las 08:00: 08:30 esta a 30 minutos, por debajo de la hora de anticipacion
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-03T08:30", "2030-06-03T09:00", 2)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-03"))
			.andExpect(jsonPath("$.error").value("La reserva debe ser en el futuro y con al menos 1 hora(s) de anticipación"));
		// Exactamente 1 hora despues si se permite
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-03T09:00", "2030-06-03T10:00", 2)
			.andExpect(status().isCreated());
	}

	@Test
	void rn04ReservarUnaSalaInactivaResponde409() throws Exception {
		crearReserva(SALA_INACTIVA, DIEGO, "2030-06-04T10:00", "2030-06-04T11:00", 1)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-04"))
			.andExpect(jsonPath("$.error").value("La sala 'Escritorio B1' no está activa"));
	}

	@Test
	void rn04ReservarConMasAsistentesQueLaCapacidadResponde409() throws Exception {
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-04T10:00", "2030-06-04T11:00", 5)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-04"))
			.andExpect(jsonPath("$.error").value("La sala 'Oficina 101' admite máximo 4 asistentes (se pidieron 5)"));
		// Con la capacidad justa si se permite
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-04T10:00", "2030-06-04T11:00", 4)
			.andExpect(status().isCreated());
	}

	@Test
	void rn05UnMiembroSuspendidoNoPuedeReservar() throws Exception {
		mvc.perform(patch("/api/miembros/" + DIEGO + "/suspender").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("SUSPENDED"));

		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-04T10:00", "2030-06-04T11:00", 2)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-05"))
			.andExpect(jsonPath("$.error").value("El miembro 'Diego Torres' no está activo y no puede reservar"));

		// Deja al miembro como estaba (ademas del rollback del test)
		mvc.perform(patch("/api/miembros/" + DIEGO + "/activar").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ACTIVE"));
		mvc.perform(get("/api/miembros/" + DIEGO).with(bearer(token))).andExpect(jsonPath("$.estado").value("ACTIVE"));
	}

	@Test
	void rn06UnMiembroEnElMaximoDeSuPlanNoPuedeReservarOtra() throws Exception {
		// Plan Basico: maximo 2 reservas activas futuras
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-04T10:00", "2030-06-04T11:00", 2).andExpect(status().isCreated());
		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-05T10:00", "2030-06-05T11:00", 2).andExpect(status().isCreated());

		crearReserva(SALA_OFICINA_101, DIEGO, "2030-06-06T10:00", "2030-06-06T11:00", 2)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-06"))
			.andExpect(jsonPath("$.error")
				.value("El miembro ya tiene 2 reserva(s) activa(s) futura(s) y su plan permite máximo 2"));
	}

	private ResultActions crearReserva(long salaId, long miembroId, String inicio, String fin, int asistentes)
			throws Exception {
		String json = """
				{"salaId": %d, "miembroId": %d, "inicio": "%s", "fin": "%s", "asistentes": %d}
				""".formatted(salaId, miembroId, inicio, fin, asistentes);
		return mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json).with(bearer(token)));
	}

}
