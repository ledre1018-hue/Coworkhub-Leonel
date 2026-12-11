package com.coworkhub.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.coworkhub.presentation.AuthTestHelper.bearer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;

/** Endpoints de catalogos y miembros contra el MySQL del 3309. Cada test hace rollback. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CatalogoYMiembrosApiTest {

	private static final String ISO_UTC = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z";

	private final MockMvc mvc;
	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	CatalogoYMiembrosApiTest(MockMvc mvc, UserAccountRepository userAccountRepository,
			PasswordEncoder passwordEncoder) {
		this.mvc = mvc;
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/** Token real del ADMIN, obtenido con POST /auth/login. */
	private String token;

	@BeforeEach
	void iniciarSesionComoAdmin() throws Exception {
		token = AuthTestHelper.token(mvc, AuthTestHelper.ADMIN);
	}

	@Test
	void crearSedeSinNombreResponde400ConCuerpoDeError() throws Exception {
		postJson("/api/sedes", """
				{"ciudad": "Cali", "direccion": "Calle 5 # 1-2", "horaApertura": "08:00", "horaCierre": "18:00"}
				""")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VALIDACION"))
			.andExpect(jsonPath("$.error").value("El nombre es obligatorio"))
			.andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC)));
	}

	@Test
	void jsonMalFormadoYParametroInvalidoResponden400() throws Exception {
		postJson("/api/sedes", "{\"nombre\": ").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VALIDACION"));
		mvc.perform(get("/api/miembros").param("estado", "BORRADO").with(bearer(token)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.codigo").value("VALIDACION"))
			.andExpect(jsonPath("$.error", containsString("estado")));
	}

	@Test
	void crearPlanConNombreRepetidoResponde409RN11() throws Exception {
		postJson("/api/planes", """
				{"nombre": "Básico", "horasIncluidasMes": 5, "descuentoExcedente": 0, "maxReservasActivas": 1}
				""")
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-11"))
			.andExpect(jsonPath("$.error", containsString("Básico")))
			.andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC)));
	}

	@Test
	void eliminarSedeConSalasResponde409RN12() throws Exception {
		mvc.perform(delete("/api/sedes/1").with(bearer(token)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-12"))
			.andExpect(jsonPath("$.error", containsString("sala")));
	}

	@Test
	void idInexistenteResponde404() throws Exception {
		for (String recurso : new String[] { "sedes", "salas", "equipamientos", "servicios-adicionales", "planes",
				"miembros" }) {
			mvc.perform(get("/api/" + recurso + "/999999").with(bearer(token)))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.codigo").value("NO_ENCONTRADO"))
				.andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC)));
		}
	}

	@Test
	void registrarMiembroCreaCuentaMemberConHashBCrypt() throws Exception {
		postJson("/api/miembros", """
				{"documento": "1099999999", "nombreCompleto": "Marta Díaz", "email": "marta.diaz@example.com",
				 "planId": 2, "username": "marta", "password": "marta123"}
				""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.estado").value("ACTIVE"))
			.andExpect(jsonPath("$.username").value("marta"))
			.andExpect(jsonPath("$.planId").value(2))
			.andExpect(jsonPath("$.password").doesNotExist());

		UserAccount cuenta = userAccountRepository.findByUsername("marta").orElseThrow();
		assertThat(cuenta.getRole()).isEqualTo(Role.MEMBER);
		assertThat(cuenta.getPassword()).startsWith("$2").isNotEqualTo("marta123");
		assertThat(passwordEncoder.matches("marta123", cuenta.getPassword())).isTrue();
	}

	@Test
	void filtrarMiembrosSuspendidosDevuelveSoloSuspendidos() throws Exception {
		mvc.perform(get("/api/miembros").param("estado", "SUSPENDED").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[*].estado", everyItem(is("SUSPENDED"))))
			.andExpect(jsonPath("$[*].password").doesNotExist());
	}

	@Test
	void salaCreadaConEquipamientoIdsQuedaConSuEquipamiento() throws Exception {
		String location = postJson("/api/salas", """
				{"nombre": "Sala Caribe", "tipo": "MEETING_ROOM", "capacidad": 6, "tarifaHora": 40000,
				 "sedeId": 1, "equipamientoIds": [1, 3]}
				""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.activa").value(true))
			.andExpect(jsonPath("$.equipamientos[*].id", containsInAnyOrder(1, 3)))
			.andReturn()
			.getResponse()
			.getHeader("Location");

		mvc.perform(get(location).with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.equipamientos[*].nombre", containsInAnyOrder("Proyector", "Videoconferencia")));
	}

	private ResultActions postJson(String url, String json) throws Exception {
		return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json).with(bearer(token)));
	}

}
