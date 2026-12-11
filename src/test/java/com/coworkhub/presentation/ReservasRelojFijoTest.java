package com.coworkhub.presentation;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.coworkhub.presentation.AuthTestHelper.bearer;

import java.math.BigDecimal;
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

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.jayway.jsonpath.JsonPath;

/**
 * Reglas de costo y de tiempo con un Clock fijo: lunes 2030-06-03 08:00. En junio de 2030 no hay reservas de import.sql
 * (sus fechas son relativas a hoy), asi el consumo del mes es solo el de cada test. Cada test hace rollback.
 * Sala 1 (Sala Andes): 50000.00/h, sede de 07:00 a 21:00. Servicios: 1 Cafe 5000.00, 2 Impresion 500.00, 3 Catering
 * 25000.00.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ReservasRelojFijoTest.RelojFijo.class)
@Transactional
class ReservasRelojFijoTest {

	@TestConfiguration
	static class RelojFijo {

		@Bean
		@Primary
		Clock relojFijo() {
			ZoneId zona = ZoneId.systemDefault();
			return Clock.fixed(LocalDateTime.of(2030, 6, 3, 8, 0).atZone(zona).toInstant(), zona);
		}

	}

	private final MockMvc mvc;
	private final MembershipPlanRepository planRepository;
	private final MemberRepository memberRepository;

	@Autowired
	ReservasRelojFijoTest(MockMvc mvc, MembershipPlanRepository planRepository, MemberRepository memberRepository) {
		this.mvc = mvc;
		this.planRepository = planRepository;
		this.memberRepository = memberRepository;
	}

	/** Token real del ADMIN, obtenido con POST /auth/login. */
	private String token;

	@BeforeEach
	void iniciarSesionComoAdmin() throws Exception {
		token = AuthTestHelper.token(mvc, AuthTestHelper.ADMIN);
	}

	@Test
	void escenario1ReservaConDosServiciosCalculaLosCostos() throws Exception {
		// Plan con 1 h incluida y 20 % de descuento: de las 2 h, 1 es gratis y 1 se cobra a 50000 x 0.80
		long miembro = crearMiembro(1, "20.00");
		crearReserva(1, miembro, "2030-06-04T10:00", "2030-06-04T12:00", 4,
				"[{\"servicioId\": 1, \"cantidad\": 3}, {\"servicioId\": 3, \"cantidad\": 2}]")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.estado").value("PENDING"))
			.andExpect(jsonPath("$.salaNombre").value("Sala Andes"))
			.andExpect(jsonPath("$.costoSala").value(40000.0))
			.andExpect(jsonPath("$.costoServicios").value(65000.0)) // 3 x 5000 + 2 x 25000
			.andExpect(jsonPath("$.costoTotal").value(105000.0))
			.andExpect(jsonPath("$.cargoCancelacion").value(0.0))
			.andExpect(jsonPath("$.servicios", hasSize(2)))
			.andExpect(jsonPath("$.servicios[0].cantidad").value(3))
			.andExpect(jsonPath("$.servicios[0].precioAplicado").value(5000.0))
			.andExpect(jsonPath("$.servicios[1].precioAplicado").value(25000.0))
			.andExpect(jsonPath("$.servicios[1].subtotal").value(50000.0));
	}

	@Test
	void escenario4DuracionDe45MinutosOFueraDeHorarioResponde409() throws Exception {
		long miembro = crearMiembro(10, "0");
		crearReserva(1, miembro, "2030-06-04T10:00", "2030-06-04T10:45", 2, null)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-02"));
		// La sede cierra a las 21:00
		crearReserva(1, miembro, "2030-06-04T20:30", "2030-06-04T21:30", 2, null)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-03"));
		// Son las 08:00: 08:30 no cumple la hora de anticipacion
		crearReserva(1, miembro, "2030-06-03T08:30", "2030-06-03T09:00", 2, null)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.codigo").value("RN-03"));
	}

	@Test
	void horasIncluidasVsExcesoConDescuentoYConsumoDelMes() throws Exception {
		// Plan: 3 h incluidas al mes, 20 % de descuento en el exceso
		long miembro = crearMiembro(3, "20.00");
		crearReserva(1, miembro, "2030-06-04T10:00", "2030-06-04T12:00", 2, null) // 2 h incluidas
			.andExpect(jsonPath("$.costoSala").value(0.0));
		crearReserva(1, miembro, "2030-06-05T10:00", "2030-06-05T12:00", 2, null) // 1 h incluida + 1 h exceso
			.andExpect(jsonPath("$.costoSala").value(40000.0));
		long c = idDe(crearReserva(1, miembro, "2030-06-06T10:00", "2030-06-06T11:00", 2, null) // 1 h exceso
			.andExpect(jsonPath("$.costoSala").value(40000.0)));
		long d = idDe(crearReserva(1, miembro, "2030-06-03T18:00", "2030-06-03T19:00", 2, null) // 1 h exceso
			.andExpect(jsonPath("$.costoSala").value(40000.0)));

		consumo(miembro).andExpect(jsonPath("$.horasIncluidas").value(3))
			.andExpect(jsonPath("$.horasConsumidas").value(6.0))
			.andExpect(jsonPath("$.horasExceso").value(3.0))
			.andExpect(jsonPath("$.totalSalas").value(120000.0))
			.andExpect(jsonPath("$.cantidadReservas").value(4));

		// C se cancela con 3 dias: sin cargo y sus horas vuelven al mes
		mvc.perform(post("/api/reservas/" + c + "/cancelar").with(bearer(token))).andExpect(jsonPath("$.cargoCancelacion").value(0.0));
		// D se cancela con 10 h: cargo del 50 % y sus horas NO vuelven
		mvc.perform(post("/api/reservas/" + d + "/cancelar").with(bearer(token))).andExpect(jsonPath("$.cargoCancelacion").value(20000.0));

		consumo(miembro).andExpect(jsonPath("$.horasConsumidas").value(5.0)) // 2 + 2 + 1 (D, con cargo)
			.andExpect(jsonPath("$.horasExceso").value(2.0))
			.andExpect(jsonPath("$.totalSalas").value(40000.0)) // solo A y B siguen vigentes
			.andExpect(jsonPath("$.cargosCancelacion").value(20000.0))
			.andExpect(jsonPath("$.cantidadReservas").value(3));
	}

	@Test
	void elPrecioAplicadoNoCambiaSiCambiaElPrecioDelServicio() throws Exception {
		long miembro = crearMiembro(10, "0");
		long id = idDe(crearReserva(1, miembro, "2030-06-04T10:00", "2030-06-04T11:00", 2,
				"[{\"servicioId\": 1, \"cantidad\": 2}]")
			.andExpect(jsonPath("$.costoServicios").value(10000.0)));

		mvc.perform(put("/api/servicios-adicionales/1").contentType(MediaType.APPLICATION_JSON)
			.content("{\"nombre\": \"Café\", \"precioUnitario\": 9000}").with(bearer(token))).andExpect(status().isOk());

		mvc.perform(get("/api/reservas/" + id).with(bearer(token)))
			.andExpect(jsonPath("$.servicios[0].precioAplicado").value(5000.0))
			.andExpect(jsonPath("$.costoServicios").value(10000.0))
			.andExpect(jsonPath("$.costoTotal").value(10000.0));

		// Agregar el mismo servicio suma la cantidad y conserva el precio aplicado; uno nuevo toma el precio vigente
		agregarServicio(id, 1, 1).andExpect(status().isOk())
			.andExpect(jsonPath("$.servicios", hasSize(1)))
			.andExpect(jsonPath("$.servicios[0].cantidad").value(3))
			.andExpect(jsonPath("$.costoServicios").value(15000.0));
		agregarServicio(id, 2, 4).andExpect(jsonPath("$.costoServicios").value(17000.0));
		mvc.perform(delete("/api/reservas/" + id + "/servicios/2").with(bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.costoServicios").value(15000.0))
			.andExpect(jsonPath("$.costoTotal").value(15000.0));

		// RN-10: confirmada ya no admite cambios de servicios
		mvc.perform(post("/api/reservas/" + id + "/confirmar").with(bearer(token))).andExpect(jsonPath("$.estado").value("CONFIRMED"));
		agregarServicio(id, 2, 1).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("RN-10"));
	}

	// ---- utilidades ----

	private long crearMiembro(int horasIncluidas, String descuento) {
		long n = planRepository.count() + 1;
		MembershipPlan plan = new MembershipPlan();
		plan.setName("Plan test " + n + " " + System.nanoTime());
		plan.setIncludedHoursPerMonth(horasIncluidas);
		plan.setOverageDiscount(new BigDecimal(descuento));
		plan.setMaxActiveBookings(10);
		planRepository.save(plan);

		Member member = new Member();
		member.setDocumentNumber("T" + System.nanoTime() % 1_000_000_000L);
		member.setFullName("Miembro Test");
		member.setEmail("test" + System.nanoTime() + "@example.com");
		member.setStatus(MemberStatus.ACTIVE);
		member.setPlan(plan);
		return memberRepository.saveAndFlush(member).getId();
	}

	private ResultActions crearReserva(long salaId, long miembroId, String inicio, String fin, int asistentes,
			String servicios) throws Exception {
		String json = """
				{"salaId": %d, "miembroId": %d, "inicio": "%s", "fin": "%s", "asistentes": %d, "servicios": %s}
				""".formatted(salaId, miembroId, inicio, fin, asistentes, servicios);
		return mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json).with(bearer(token)));
	}

	private ResultActions agregarServicio(long reservaId, long servicioId, int cantidad) throws Exception {
		return mvc.perform(post("/api/reservas/" + reservaId + "/servicios").contentType(MediaType.APPLICATION_JSON)
			.content("{\"servicioId\": %d, \"cantidad\": %d}".formatted(servicioId, cantidad)).with(bearer(token)));
	}

	private ResultActions consumo(long miembroId) throws Exception {
		return mvc.perform(get("/api/miembros/" + miembroId + "/consumo").param("mes", "2030-06").with(bearer(token)))
			.andExpect(status().isOk());
	}

	private static long idDe(ResultActions resultado) throws Exception {
		resultado.andExpect(status().isCreated());
		Number id = JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
		return id.longValue();
	}

}
