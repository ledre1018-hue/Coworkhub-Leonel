package com.coworkhub.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.coworkhub.persistence.repository.UserAccountRepository;

/**
 * API REST sin estado: sin sesion ni CSRF, autenticacion con JWT en Authorization: Bearer. Los permisos por rol y por
 * dueno (RN-13) se declaran con @PreAuthorize en los controladores (expresiones en {@link Permisos}).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
			RespuestaErrorSeguridad respuestaError) throws Exception {
		http.csrf(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.POST, "/auth/login")
				.permitAll()
				.requestMatchers(HttpMethod.GET, "/actuator/health")
				.permitAll()
				.requestMatchers("/doc/**", "/v3/api-docs", "/v3/api-docs/**")
				.permitAll()
				.requestMatchers("/error")
				.permitAll()
				// Frontend estatico (src/main/resources/static): solo las paginas y sus recursos
				.requestMatchers(HttpMethod.GET, "/", "/index.html", "/app.html", "/css/**", "/js/**", "/favicon.ico")
				.permitAll()
				.anyRequest()
				.authenticated())
			.exceptionHandling(e -> e.authenticationEntryPoint(respuestaError).accessDeniedHandler(respuestaError))
			.addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	/** Usuarios de user_accounts; el AuthenticationManager los valida con el PasswordEncoder BCrypt del proyecto. */
	@Bean
	public UserDetailsService userDetailsService(UserAccountRepository userAccountRepository) {
		return username -> userAccountRepository.findByUsername(username)
			.map(cuenta -> User.withUsername(cuenta.getUsername())
				.password(cuenta.getPassword())
				.roles(cuenta.getRole().name())
				.build())
			.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

}
