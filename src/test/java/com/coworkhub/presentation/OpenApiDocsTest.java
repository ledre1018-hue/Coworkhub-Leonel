package com.coworkhub.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Documentacion OpenAPI, publica (sin token): JSON en /v3/api-docs (completo y por grupos) e interfaz en /doc/swagger-ui.html. */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocsTest {

	private static final String[] PATHS_PRINCIPALES = { "/api/sedes", "/api/sedes/{id}", "/api/salas",
			"/api/salas/{id}", "/api/equipamientos", "/api/servicios-adicionales", "/api/planes", "/api/miembros",
			"/api/miembros/{id}/consumo", "/api/miembros/{id}/suspender", "/api/disponibilidad", "/api/reservas",
			"/api/reservas/{id}", "/api/reservas/{id}/servicios", "/api/reservas/{id}/cancelar", "/auth/login", "/auth/perfil" };

	private final MockMvc mvc;

	@Autowired
	OpenApiDocsTest(MockMvc mvc) {
		this.mvc = mvc;
	}

	@Test
	void apiDocsRespondeConLaApiCompleta() throws Exception {
		ResultActions docs = mvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("CoWorkHub API"))
			.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
			.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
			.andExpect(jsonPath("$.security[0]", hasKey("bearerAuth")))
			.andExpect(jsonPath("$.components.schemas.ErrorResponse").exists());
		for (String path : PATHS_PRINCIPALES) {
			docs.andExpect(jsonPath("$.paths['" + path + "']").exists());
		}
	}

	@Test
	void cadaGrupoRespondeConSusPaths() throws Exception {
		mvc.perform(get("/v3/api-docs/catalogos")).andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/planes']").exists())
			.andExpect(jsonPath("$.paths['/api/reservas']").doesNotExist());
		mvc.perform(get("/v3/api-docs/miembros")).andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/miembros/{id}/consumo']").exists());
		mvc.perform(get("/v3/api-docs/reservas")).andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/reservas/{id}/cancelar']").exists());
		mvc.perform(get("/v3/api-docs/autenticacion")).andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/auth/login']").exists())
			.andExpect(jsonPath("$.paths['/auth/perfil']").exists());
		mvc.perform(get("/v3/api-docs/disponibilidad")).andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/disponibilidad']").exists());
	}

	@Test
	void swaggerUiResponde() throws Exception {
		int estado = mvc.perform(get("/doc/swagger-ui.html")).andReturn().getResponse().getStatus();
		assertThat(estado).isIn(200, 301, 302);
		mvc.perform(get("/doc/swagger-ui/index.html")).andExpect(status().isOk());
	}

}
