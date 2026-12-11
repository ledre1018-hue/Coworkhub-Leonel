package com.coworkhub.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static com.coworkhub.presentation.AuthTestHelper.bearer;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import com.coworkhub.persistence.repository.BookingRepository;

/**
 * Escenario 13: dos solicitudes simultaneas a la misma sala y hora. SIN @Transactional en el test: cada hilo confirma
 * su propia transaccion, como en produccion. Al final se borran las reservas creadas.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReservaConcurrenciaTest {

	private static final long SALA = 1;

	private final MockMvc mvc;
	private final BookingRepository bookingRepository;
	private final LocalDate dia;

	@Autowired
	ReservaConcurrenciaTest(MockMvc mvc, BookingRepository bookingRepository, Clock clock) {
		this.mvc = mvc;
		this.bookingRepository = bookingRepository;
		this.dia = LocalDate.now(clock).plusDays(10); // sin reservas de import.sql
	}

	/** Token real del ADMIN, obtenido con POST /auth/login. */
	private String token;

	@BeforeEach
	void iniciarSesionComoAdmin() throws Exception {
		token = AuthTestHelper.token(mvc, AuthTestHelper.ADMIN);
	}

	@AfterEach
	void borrarReservasCreadas() {
		bookingRepository.deleteAll(bookingRepository.findByRoomIdAndStartTimeBetween(SALA, dia.atStartOfDay(),
				dia.plusDays(1).atStartOfDay().minusNanos(1)));
	}

	@Test
	void escenario13DosSolicitudesSimultaneasUna201YOtra409() throws Exception {
		CountDownLatch salida = new CountDownLatch(1);
		ExecutorService hilos = Executors.newFixedThreadPool(2);
		try {
			List<Future<MockHttpServletResponse>> respuestas = new ArrayList<>();
			for (long miembro : new long[] { 1, 3 }) { // Ana y Carla, ambas ACTIVE
				String json = """
						{"salaId": %d, "miembroId": %d, "inicio": "%sT10:00", "fin": "%sT11:00", "asistentes": 2}
						""".formatted(SALA, miembro, dia, dia);
				respuestas.add(hilos.submit(() -> {
					salida.await();
					return mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json).with(bearer(token)))
						.andReturn()
						.getResponse();
				}));
			}
			salida.countDown(); // las dos arrancan a la vez

			List<Integer> estados = new ArrayList<>();
			MockHttpServletResponse rechazada = null;
			for (Future<MockHttpServletResponse> f : respuestas) {
				MockHttpServletResponse r = f.get();
				estados.add(r.getStatus());
				if (r.getStatus() == 409) {
					rechazada = r;
				}
			}
			assertThat(estados).containsExactlyInAnyOrder(201, 409);
			assertThat(rechazada.getContentAsString()).contains("\"codigo\":\"RN-01\"");
			assertThat(bookingRepository.countOverlapping(SALA, dia.atTime(10, 0), dia.atTime(11, 0))).isEqualTo(1);
		}
		finally {
			hilos.shutdownNow();
		}
	}

}
