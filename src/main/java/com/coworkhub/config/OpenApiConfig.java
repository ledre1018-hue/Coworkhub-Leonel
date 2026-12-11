package com.coworkhub.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Documentacion OpenAPI. El esquema "bearerAuth" se declara como requisito global para que Swagger UI muestre el
 * boton Authorize; la seguridad real (JWT) llega en la fase de seguridad.
 */
@Configuration
public class OpenApiConfig {

	public static final String BEARER_AUTH = "bearerAuth";

	@Bean
	public OpenAPI coworkhubOpenApi() {
		return new OpenAPI()
			.info(new Info().title("CoWorkHub API")
				.version("1.0.0")
				.description("""
						API REST de CoWorkHub para gestionar una red de espacios de coworking: sedes, salas, \
						equipamientos, servicios adicionales, planes de membresía, miembros, disponibilidad y \
						reservas con cálculo de costos, cancelaciones y consumo mensual.

						Todos los errores responden con el mismo cuerpo: \
						`{"error": "mensaje", "codigo": "RN-xx | VALIDACION | NO_ENCONTRADO | ERROR_INTERNO", \
						"timestamp": "2030-06-03T13:00:00Z"}`.

						Autenticación: inicia sesión con POST /auth/login y usa el token en el botón Authorize \
						(Authorization: Bearer <token>). Todos los endpoints exigen token salvo /auth/login. Roles: \
						ADMIN, RECEPTIONIST y MEMBER; un MEMBER solo opera sobre su propio miembro y sus reservas \
						(RN-13). Sin token o con token inválido: 401 NO_AUTENTICADO; sin permiso: 403 ACCESO_DENEGADO."""))
			.components(new Components().addSecuritySchemes(BEARER_AUTH,
					new SecurityScheme().type(SecurityScheme.Type.HTTP)
						.scheme("bearer")
						.bearerFormat("JWT")
						.description("Token JWT obtenido con POST /auth/login")))
			.addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
	}

	@Bean
	public GroupedOpenApi autenticacionApi() {
		return GroupedOpenApi.builder()
			.group("autenticacion")
			.displayName("Autenticación")
			.pathsToMatch("/auth/**")
			.build();
	}

	@Bean
	public GroupedOpenApi catalogosApi() {
		return GroupedOpenApi.builder()
			.group("catalogos")
			.displayName("Catálogos")
			.pathsToMatch("/api/sedes/**", "/api/salas/**", "/api/equipamientos/**", "/api/servicios-adicionales/**",
					"/api/planes/**")
			.build();
	}

	@Bean
	public GroupedOpenApi miembrosApi() {
		return GroupedOpenApi.builder()
			.group("miembros")
			.displayName("Miembros")
			.pathsToMatch("/api/miembros/**")
			.build();
	}

	@Bean
	public GroupedOpenApi reservasApi() {
		return GroupedOpenApi.builder()
			.group("reservas")
			.displayName("Reservas")
			.pathsToMatch("/api/reservas/**")
			.build();
	}

	@Bean
	public GroupedOpenApi disponibilidadApi() {
		return GroupedOpenApi.builder()
			.group("disponibilidad")
			.displayName("Disponibilidad")
			.pathsToMatch("/api/disponibilidad/**")
			.build();
	}

}
