package com.coworkhub.presentation;

import static com.coworkhub.presentation.AuthTestHelper.ADMIN;
import static com.coworkhub.presentation.AuthTestHelper.ANA;
import static com.coworkhub.presentation.AuthTestHelper.RECEPCION;
import static com.coworkhub.presentation.AuthTestHelper.bearer;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.config.security.JwtService;
import com.coworkhub.persistence.entity.Role;

/**
 * Seguridad (RF-08, RN-13): login, perfil, 401/403 con el cuerpo de error unico y permisos por rol y por dueno.
 * Datos de import.sql: ana = miembro 1 (reservas 1, 5, 8, 13), luis = miembro 2 (reservas 2, 7, 9, 14).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguridadTest {

	private static final String ISO_UTC = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z";

	private final MockMvc mvc;
	private final String secreto;
	private final Clock clock;

	@Autowired
	SeguridadTest(MockMvc mvc, @Value("${coworkhub.jwt.secret}") String secreto, Clock clock) {
		this.mvc = mvc;
		this.secreto = secreto;
		this.clock = clock;
	}

	// ---------------------------------------------------------------- login y perfil

	@Test
	void loginCorrectoDevuelveTokenBearer() throws Exception {
		login("leonel", "leo1018").andExpect(status().isOk())
			.andExpect(jsonPath("$.token", not(emptyString())))
			.andExpect(jsonPath("$.tipo").value("Bearer"))
			.andExpect(jsonPath("$.expiraEn").value(3600));
	}

	@Test
	void loginIncorrectoResponde401ConCuerpoDeError() throws Exception {
		login("ana", "clave-mala").andExpect(status().isUnauthorized()).andExpect(cuerpoDeError("NO_AUTENTICADO"));
		login("nadie", "x").andExpect(status().isUnauthorized()).andExpect(cuerpoDeError("NO_AUTENTICADO"));
	}

	@Test
	void perfilDevuelveUsuarioRolYMiembro() throws Exception {
		mvc.perform(get("/auth/perfil").with(bearer(AuthTestHelper.token(mvc, ANA))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.usuario").value("ana"))
			.andExpect(jsonPath("$.rol").value("MEMBER"))
			.andExpect(jsonPath("$.miembroId").value(1));
		mvc.perform(get("/auth/perfil").with(bearer(AuthTestHelper.token(mvc, ADMIN))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.usuario").value("leonel"))
			.andExpect(jsonPath("$.rol").value("ADMIN"))
			.andExpect(jsonPath("$.miembroId").value(nullValue()));
	}

	@Test
	void endpointsPublicosNoPidenToken() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
	}

	// ---------------------------------------------------------------- escenario 10: 401

	@Test
	void escenario10SinTokenResponde401() throws Exception {
		mvc.perform(get("/api/sedes")).andExpect(status().isUnauthorized()).andExpect(cuerpoDeError("NO_AUTENTICADO"));
	}

	@Test
	void escenario10TokenAlteradoResponde401() throws Exception {
		// Se cambia el rol del payload a ADMIN sin volver a firmar
		String[] partes = AuthTestHelper.token(mvc, ANA).split("\\.");
		String payload = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
		String alterado = Base64.getUrlEncoder()
			.withoutPadding()
			.encodeToString(payload.replace("MEMBER", "ADMIN").getBytes(StandardCharsets.UTF_8));
		String token = partes[0] + "." + alterado + "." + partes[2];

		mvc.perform(get("/api/sedes").with(bearer(token)))
			.andExpect(status().isUnauthorized())
			.andExpect(cuerpoDeError("NO_AUTENTICADO"));
		mvc.perform(get("/api/sedes").header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-jwt"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void escenario10TokenVencidoResponde401() throws Exception {
		// Emitido con un Clock fijo hace 2 horas: vencio hace 1 hora
		Clock haceDosHoras = Clock.fixed(Instant.now(clock).minus(Duration.ofHours(2)), ZoneId.systemDefault());
		String vencido = new JwtService(secreto, 60, haceDosHoras).emitir("ana", Role.MEMBER, 1L).token();

		mvc.perform(get("/api/sedes").with(bearer(vencido)))
			.andExpect(status().isUnauthorized())
			.andExpect(cuerpoDeError("NO_AUTENTICADO"))
			.andExpect(jsonPath("$.error", containsString("expiró")));
	}

	// ---------------------------------------------------------------- 403 por rol y por dueno (RN-13)

	@Test
	void escenario9AnaNoPuedeVerLaReservaDeLuis() throws Exception {
		String ana = AuthTestHelper.token(mvc, ANA);
		mvc.perform(get("/api/reservas/2").with(bearer(ana)))
			.andExpect(status().isForbidden())
			.andExpect(cuerpoDeError("ACCESO_DENEGADO"));
		mvc.perform(get("/api/reservas/1").with(bearer(ana))).andExpect(status().isOk());
		mvc.perform(get("/api/reservas/999999").with(bearer(ana))).andExpect(status().isNotFound());
	}

	@Test
	void memberNoPuedeCrearSedes() throws Exception {
		mvc.perform(post("/api/sedes").with(bearer(AuthTestHelper.token(mvc, ANA)))
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"nombre\": \"Sede X\", \"ciudad\": \"Cali\", \"direccion\": \"Calle 1\", \"horaApertura\": \"08:00\", \"horaCierre\": \"18:00\"}"))
			.andExpect(status().isForbidden())
			.andExpect(cuerpoDeError("ACCESO_DENEGADO"));
	}

	@Test
	void recepcionistaPuedeCrearUnMiembro() throws Exception {
		mvc.perform(post("/api/miembros").with(bearer(AuthTestHelper.token(mvc, RECEPCION)))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{"documento": "1088888888", "nombreCompleto": "Pedro Rojas", "email": "pedro.rojas@example.com",
					 "planId": 1, "username": "pedro", "password": "pedro123"}
					"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.username").value("pedro"));
	}

	@Test
	void memberNoPuedeConfirmarReservas() throws Exception {
		// Ni siquiera una propia: confirmar es solo para ADMIN y RECEPTIONIST
		mvc.perform(post("/api/reservas/5/confirmar").with(bearer(AuthTestHelper.token(mvc, ANA))))
			.andExpect(status().isForbidden())
			.andExpect(cuerpoDeError("ACCESO_DENEGADO"));
	}

	@Test
	void memberVeSuConsumoPeroNoElDeOtro() throws Exception {
		String ana = AuthTestHelper.token(mvc, ANA);
		String mes = LocalDate.now(clock).toString().substring(0, 7);
		mvc.perform(get("/api/miembros/1/consumo").param("mes", mes).with(bearer(ana)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.miembroId").value(1));
		mvc.perform(get("/api/miembros/2/consumo").param("mes", mes).with(bearer(ana)))
			.andExpect(status().isForbidden())
			.andExpect(cuerpoDeError("ACCESO_DENEGADO"));
		mvc.perform(get("/api/miembros/1").with(bearer(ana))).andExpect(status().isOk());
		mvc.perform(get("/api/miembros/2").with(bearer(ana))).andExpect(status().isForbidden());
		mvc.perform(get("/api/miembros").with(bearer(ana))).andExpect(status().isForbidden());
	}

	@Test
	void memberSoloOperaSobreSusReservas() throws Exception {
		String ana = AuthTestHelper.token(mvc, ANA);
		String dia = LocalDate.now(clock).plusDays(12).toString();
		String reserva = """
				{"salaId": 1, "miembroId": %d, "inicio": "%sT10:00", "fin": "%sT11:00", "asistentes": 2}
				""";
		// Crear con el miembroId de otro: 403; con el propio: 201
		mvc.perform(post("/api/reservas").with(bearer(ana))
			.contentType(MediaType.APPLICATION_JSON)
			.content(reserva.formatted(2, dia, dia))).andExpect(status().isForbidden());
		mvc.perform(post("/api/reservas").with(bearer(ana))
			.contentType(MediaType.APPLICATION_JSON)
			.content(reserva.formatted(1, dia, dia))).andExpect(status().isCreated());
		// Listar: solo ?miembroId= propio
		mvc.perform(get("/api/reservas").param("miembroId", "1").with(bearer(ana)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[*].miembroId", everyItem(is(1))));
		mvc.perform(get("/api/reservas").param("miembroId", "2").with(bearer(ana))).andExpect(status().isForbidden());
		mvc.perform(get("/api/reservas").param("estado", "PENDING").with(bearer(ana))).andExpect(status().isForbidden());
		mvc.perform(get("/api/reservas").param("salaId", "1").param("fecha", dia).with(bearer(ana)))
			.andExpect(status().isForbidden());
		// Servicios y cancelacion de una reserva ajena: 403
		mvc.perform(post("/api/reservas/7/servicios").with(bearer(ana))
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"servicioId\": 1, \"cantidad\": 1}")).andExpect(status().isForbidden());
		mvc.perform(post("/api/reservas/7/cancelar").with(bearer(ana))).andExpect(status().isForbidden());
	}

	@Test
	void adminPuedeConsultarTodo() throws Exception {
		String leonel = AuthTestHelper.token(mvc, ADMIN);
		mvc.perform(get("/api/sedes").with(bearer(leonel))).andExpect(status().isOk());
		mvc.perform(get("/api/reservas/2").with(bearer(leonel))).andExpect(status().isOk());
		mvc.perform(get("/api/reservas").param("estado", "PENDING").with(bearer(leonel))).andExpect(status().isOk());
	}

	// ---------------------------------------------------------------- utilidades

	private ResultActions login(String usuario, String clave) throws Exception {
		return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
			.content("{\"username\": \"%s\", \"password\": \"%s\"}".formatted(usuario, clave)));
	}

	private static ResultMatcher cuerpoDeError(String codigo) {
		return resultado -> {
			jsonPath("$.error", not(emptyString())).match(resultado);
			jsonPath("$.codigo").value(codigo).match(resultado);
			jsonPath("$.timestamp", matchesPattern(ISO_UTC)).match(resultado);
		};
	}

}
