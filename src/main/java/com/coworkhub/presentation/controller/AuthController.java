package com.coworkhub.presentation.controller;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coworkhub.business.service.AuthService;
import com.coworkhub.config.security.UsuarioAutenticado;
import com.coworkhub.presentation.doc.ApiDoc;
import com.coworkhub.presentation.dto.ErrorResponse;
import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.LoginResponse;
import com.coworkhub.presentation.dto.PerfilResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión con JWT y perfil del usuario autenticado (RF-08)")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@Operation(summary = "Iniciar sesión", description = "Valida usuario y contraseña (BCrypt) y devuelve un JWT HS256 "
			+ "válido por 60 minutos con los claims sub (usuario), rol y miembroId (si tiene). Enviarlo después en "
			+ "Authorization: Bearer <token> (botón Authorize).\n\n**Público:** no requiere token.")
	@SecurityRequirements
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Credenciales correctas: token emitido"),
			@ApiResponse(responseCode = "400", description = ApiDoc.D400, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E400_LOGIN))),
			@ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos", content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401_LOGIN))) })
	@PostMapping("/login")
	public LoginResponse login(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Credenciales", required = true,
					content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = LoginRequest.class), examples = {
							@ExampleObject(name = "ADMIN", value = "{\"username\": \"admin\", \"password\": \"admin123\"}"),
							@ExampleObject(name = "RECEPTIONIST", value = "{\"username\": \"recepcion\", \"password\": \"recep123\"}"),
							@ExampleObject(name = "MEMBER (Ana)", value = "{\"username\": \"ana\", \"password\": \"ana123\"}"),
							@ExampleObject(name = "MEMBER (Luis)", value = "{\"username\": \"luis\", \"password\": \"luis123\"}") }))
			@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@Operation(summary = "Perfil del usuario autenticado", description = "Devuelve el usuario, el rol y el miembroId del token."
			+ ApiDoc.ROL_TODOS)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Perfil del token"),
			@ApiResponse(responseCode = "401", description = ApiDoc.D401, content = @Content(mediaType = ApiDoc.JSON, schema = @Schema(implementation = ErrorResponse.class),
					examples = @ExampleObject(value = ApiDoc.E401))) })
	@GetMapping("/perfil")
	public PerfilResponse perfil(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		return new PerfilResponse(usuario.usuario(), usuario.rol(), usuario.miembroId());
	}

}
