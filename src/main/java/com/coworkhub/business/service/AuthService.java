package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.LoginResponse;

public interface AuthService {

	/** RF-08: valida usuario y contraseña (BCrypt) y emite el JWT. Credenciales invalidas: AuthenticationException. */
	LoginResponse login(LoginRequest request);

}
