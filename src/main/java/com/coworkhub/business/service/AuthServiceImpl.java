package com.coworkhub.business.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.config.security.JwtService;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.LoginResponse;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserAccountRepository userAccountRepository;
	private final MemberRepository memberRepository;
	private final JwtService jwtService;

	public AuthServiceImpl(AuthenticationManager authenticationManager, UserAccountRepository userAccountRepository,
			MemberRepository memberRepository, JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.userAccountRepository = userAccountRepository;
		this.memberRepository = memberRepository;
		this.jwtService = jwtService;
	}

	@Override
	public LoginResponse login(LoginRequest request) {
		// Valida contra user_accounts con el PasswordEncoder BCrypt; si falla lanza BadCredentialsException (401)
		authenticationManager.authenticate(
				UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
		UserAccount cuenta = userAccountRepository.findByUsername(request.username())
			.orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));
		Long miembroId = memberRepository.findByUserAccountUsername(cuenta.getUsername()).map(Member::getId).orElse(null);
		JwtService.TokenEmitido token = jwtService.emitir(cuenta.getUsername(), cuenta.getRole(), miembroId);
		return new LoginResponse(token.token(), "Bearer", token.segundosVigencia());
	}

}
