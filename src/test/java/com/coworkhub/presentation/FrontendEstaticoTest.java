package com.coworkhub.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Fase 7: el frontend estatico es publico y la API sigue protegida. */
@SpringBootTest
@AutoConfigureMockMvc
class FrontendEstaticoTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void laRaizSirveElLoginSinToken() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
	}

	@Test
	void lasPaginasYRecursosSonPublicos() throws Exception {
		mvc.perform(get("/index.html")).andExpect(status().isOk()).andExpect(content().string(containsString("form-login")));
		mvc.perform(get("/app.html")).andExpect(status().isOk());
		mvc.perform(get("/css/estilos.css")).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/css"));
		mvc.perform(get("/js/api.js")).andExpect(status().isOk());
		mvc.perform(get("/js/app.js")).andExpect(status().isOk());
	}

	@Test
	void laApiSigueProtegidaSinToken() throws Exception {
		mvc.perform(get("/api/sedes"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"))
				.andExpect(jsonPath("$.error").isNotEmpty())
				.andExpect(jsonPath("$.timestamp").isNotEmpty());
	}
}
