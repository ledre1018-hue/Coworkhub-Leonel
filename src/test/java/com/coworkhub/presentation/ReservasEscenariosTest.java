package com.coworkhub.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.coworkhub.presentation.AuthTestHelper.bearer;

import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Escenarios que usan los datos de import.sql (fechas relativas a hoy), con el reloj real. Cada test hace rollback.
 * Reservas de import.sql: 1 = escenario 5 (+30 h), 2 = escenario 6 (+5 h), 3 = escenario 7 (+90 min),
 * 4 = escenario 3 (manana 09:00-10:00, sala 4), 6 = PENDING sala 1 en 2 dias 10:00-12:00, 14 = escenario 8 (CANCELLED).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservasEscenariosTest {

	private final MockMvc mvc;
	private final LocalDate hoy;

	@Autowired
	ReservasEscenariosTest(MockMvc mvc, Clock clock) {
		this.mvc = mvc;
		this.hoy = LocalDate.now(clock);
	}

	/** Token real del ADMIN, obtenido con POST /auth/login. */
	private String token;

	@BeforeEach
	void iniciarSesionComoAdmin() throws Exception {
		token = AuthTestHelper.token(mvc, AuthTestHelper.ADMIN);
	}

	@Test
	void escenario2TraslapeResponde409RN01() throws Exception {
		// La sala 1 tiene una PENDING en 2 dias de 10:00 a 12:00
		crearReserva(1, 1, hoy.plusDays(2) + "T11:00", hoy.plusDays(2) + "T12:00", 4)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-01"));
	}

	@Test
	void escenario3ReservaContiguaResponde201() throws Exception {
		// La sala 4 tiene una PENDING manana de 09:00 a 10:00: 10:00-11:00 no se cruza
		crearReserva(4, 1, hoy.plusDays(1) + "T10:00", hoy.plusDays(1) + "T11:00", 4)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.estado").value("PENDING"))
			.andExpect(jsonPath("$.salaId").value(4));
	}

	@Test
	void escenario5CancelarCon30HorasNoTieneCargo() throws Exception {
		mvc.perform(post("/api/reservas/1/cancelar").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("CANCELLED"))
			.andExpect(jsonPath("$.cargoCancelacion").value(0.0));
	}

	@Test
	void escenario6CancelarCon5HorasCobraElCincuentaPorCiento() throws Exception {
		// costoSala de la reserva 2 = 30000.00
		mvc.perform(post("/api/reservas/2/cancelar").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("CANCELLED"))
			.andExpect(jsonPath("$.cargoCancelacion").value(15000.0));
	}

	@Test
	void escenario7CancelarConMenosDe2HorasResponde409RN08YNoCambiaNada() throws Exception {
		mvc.perform(post("/api/reservas/3/cancelar").with(bearer(token)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-08"));
		mvc.perform(get("/api/reservas/3").with(bearer(token)))
			.andExpect(jsonPath("$.estado").value("CONFIRMED"))
			.andExpect(jsonPath("$.cargoCancelacion").value(0.0));
	}

	@Test
	void escenario8ConfirmarUnaCanceladaResponde409RN09() throws Exception {
		mvc.perform(post("/api/reservas/14/confirmar").with(bearer(token)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-09"))
			.andExpect(jsonPath("$.error", containsString("CANCELLED")));
	}

	@Test
	void escenario11EliminarSalaConReservasFuturasResponde409RN12() throws Exception {
		mvc.perform(delete("/api/salas/1").with(bearer(token)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-12"));
	}

	@Test
	void disponibilidadExcluyeTraslapesYAceptaContiguas() throws Exception {
		String manana = hoy.plusDays(1).toString();
		// 09:00-10:00: la sala 4 esta ocupada; la 6 esta inactiva
		mvc.perform(get("/api/disponibilidad").param("sedeId", "2")
			.param("fecha", manana)
			.param("horaInicio", "09:00")
			.param("horaFin", "10:00").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].id", not(hasItem(4))))
			.andExpect(jsonPath("$[*].id", not(hasItem(6))))
			.andExpect(jsonPath("$[*].activa", everyItem(is(true))));
		// 10:00-11:00: la de 09:00-10:00 termina justo al empezar, la sala 4 esta libre
		mvc.perform(get("/api/disponibilidad").param("sedeId", "2")
			.param("fecha", manana)
			.param("horaInicio", "10:00")
			.param("horaFin", "11:00")
			.param("capacidadMinima", "5")
			.param("equipamientoIds", "1,2").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].id").value(4));
	}

	@Test
	void listarReservasExigeExactamenteUnFiltro() throws Exception {
		mvc.perform(get("/api/reservas").param("miembroId", "1").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].miembroId", everyItem(is(1))));
		mvc.perform(get("/api/reservas").param("salaId", "4").param("fecha", hoy.plusDays(1).toString()).with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(4));
		mvc.perform(get("/api/reservas").param("estado", "CANCELLED").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].estado", everyItem(is("CANCELLED"))));
		mvc.perform(get("/api/reservas").with(bearer(token))).andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VALIDACION"));
		mvc.perform(get("/api/reservas").param("miembroId", "1").param("estado", "PENDING").with(bearer(token)))
			.andExpect(status().isBadRequest());
		mvc.perform(get("/api/reservas").param("salaId", "4").with(bearer(token))).andExpect(status().isBadRequest());
	}

	@Test
	void consumoConMesInvalidoResponde400YMiembroInexistente404() throws Exception {
		mvc.perform(get("/api/miembros/1/consumo").param("mes", "2026-13").with(bearer(token)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VALIDACION"));
		mvc.perform(get("/api/miembros/999/consumo").param("mes", "2026-12").with(bearer(token)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"));
	}

	private ResultActions crearReserva(long salaId, long miembroId, String inicio, String fin, int asistentes)
			throws Exception {
		String json = """
				{"salaId": %d, "miembroId": %d, "inicio": "%s", "fin": "%s", "asistentes": %d}
				""".formatted(salaId, miembroId, inicio, fin, asistentes);
		return mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json).with(bearer(token)));
	}

}
