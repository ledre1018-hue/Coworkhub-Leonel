package com.coworkhub.config.security;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.coworkhub.persistence.entity.Role;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * Emite y valida los JWT (HS256). El tiempo de emision y de vencimiento sale del Clock del proyecto.
 */
@Service
public class JwtService {

	static final String CLAIM_ROL = "rol";
	static final String CLAIM_MIEMBRO = "miembroId";
	private static final int MIN_BYTES_SECRETO = 32;

	private final byte[] secreto;
	private final Duration expiracion;
	private final Clock clock;

	public JwtService(@Value("${coworkhub.jwt.secret}") String secreto,
			@Value("${coworkhub.jwt.expiration-minutes}") long minutosExpiracion, Clock clock) {
		this.secreto = secreto.getBytes(StandardCharsets.UTF_8);
		this.expiracion = Duration.ofMinutes(minutosExpiracion);
		this.clock = clock;
	}

	@PostConstruct
	void validarConfiguracion() {
		if (secreto.length < MIN_BYTES_SECRETO) {
			throw new IllegalStateException("coworkhub.jwt.secret (variable JWT_SECRET) debe tener al menos "
					+ MIN_BYTES_SECRETO + " caracteres para HS256, pero tiene " + secreto.length);
		}
		if (expiracion.isNegative() || expiracion.isZero()) {
			throw new IllegalStateException("coworkhub.jwt.expiration-minutes debe ser mayor que 0");
		}
	}

	/** Token emitido con su vencimiento. */
	public record TokenEmitido(String token, Instant expira, long segundosVigencia) {
	}

	public TokenEmitido emitir(String usuario, Role rol, Long miembroId) {
		Instant ahora = Instant.now(clock);
		Instant expira = ahora.plus(expiracion);
		JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder().subject(usuario)
			.claim(CLAIM_ROL, rol.name())
			.issueTime(Date.from(ahora))
			.expirationTime(Date.from(expira));
		if (miembroId != null) {
			claims.claim(CLAIM_MIEMBRO, miembroId);
		}
		try {
			SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims.build());
			jwt.sign(new MACSigner(secreto));
			return new TokenEmitido(jwt.serialize(), expira, expiracion.toSeconds());
		}
		catch (JOSEException ex) {
			throw new IllegalStateException("No se pudo firmar el JWT", ex);
		}
	}

	/** Verifica firma (solo HS256), vencimiento y claims; devuelve el usuario del token. */
	public UsuarioAutenticado validar(String token) {
		try {
			SignedJWT jwt = SignedJWT.parse(token);
			if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(secreto))) {
				throw new TokenInvalidoException("El token no es válido: la firma no coincide");
			}
			JWTClaimsSet claims = jwt.getJWTClaimsSet();
			Date exp = claims.getExpirationTime();
			if (exp == null || !Instant.now(clock).isBefore(exp.toInstant())) {
				throw new TokenInvalidoException("El token expiró; inicia sesión de nuevo");
			}
			String usuario = claims.getSubject();
			String rol = claims.getStringClaim(CLAIM_ROL);
			if (usuario == null || rol == null) {
				throw new TokenInvalidoException("El token no es válido: faltan claims");
			}
			Long miembroId = claims.getLongClaim(CLAIM_MIEMBRO);
			return new UsuarioAutenticado(usuario, Role.valueOf(rol), miembroId);
		}
		catch (ParseException | JOSEException | IllegalArgumentException ex) {
			throw new TokenInvalidoException("El token no es válido");
		}
	}

}
