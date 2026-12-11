package com.coworkhub.presentation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.jayway.jsonpath.JsonPath;

/** Obtiene tokens reales con POST /auth/login y los agrega a las peticiones de MockMvc. */
public final class AuthTestHelper {

	public static final String ADMIN = "leonel";
	public static final String RECEPCION = "recepcion";
	public static final String ANA = "ana";
	public static final String LUIS = "luis";

	private AuthTestHelper() {
	}

	/** Token de uno de los usuarios de import.sql (leonel, recepcion, ana, luis). */
	public static String token(MockMvc mvc, String usuario) throws Exception {
		String clave = switch (usuario) {
			case ADMIN -> "leo1018";
			case RECEPCION -> "recep123";
			case ANA -> "ana123";
			case LUIS -> "luis123";
			default -> throw new IllegalArgumentException("Usuario de prueba desconocido: " + usuario);
		};
		return token(mvc, usuario, clave);
	}

	public static String token(MockMvc mvc, String usuario, String clave) throws Exception {
		MvcResult resultado = mvc
			.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\": \"%s\", \"password\": \"%s\"}".formatted(usuario, clave)))
			.andReturn();
		if (resultado.getResponse().getStatus() != 200) {
			throw new IllegalStateException("Login de " + usuario + " fallo: " + resultado.getResponse().getStatus());
		}
		return JsonPath.read(resultado.getResponse().getContentAsString(), "$.token");
	}

	/** Agrega Authorization: Bearer &lt;token&gt;. */
	public static RequestPostProcessor bearer(String token) {
		return request -> {
			request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
			return request;
		};
	}

}
