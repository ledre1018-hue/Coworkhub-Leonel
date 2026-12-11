package com.coworkhub.config.security;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lee "Authorization: Bearer &lt;token&gt;". Si el token es valido autentica la peticion; si no, la deja anonima y
 * guarda el motivo para que el AuthenticationEntryPoint responda 401 con un mensaje claro.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	static final String ATRIBUTO_ERROR_TOKEN = JwtAuthenticationFilter.class.getName() + ".error";
	private static final String PREFIJO = "Bearer ";

	private final JwtService jwtService;

	public JwtAuthenticationFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.regionMatches(true, 0, PREFIJO, 0, PREFIJO.length())) {
			try {
				UsuarioAutenticado usuario = jwtService.validar(header.substring(PREFIJO.length()).trim());
				var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.rol().name()));
				SecurityContextHolder.getContext()
					.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(usuario, null, autoridades));
			}
			catch (TokenInvalidoException ex) {
				SecurityContextHolder.clearContext();
				request.setAttribute(ATRIBUTO_ERROR_TOKEN, ex.getMessage());
			}
		}
		chain.doFilter(request, response);
	}

}
