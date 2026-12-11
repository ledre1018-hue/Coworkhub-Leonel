package com.coworkhub.config.security;

import com.coworkhub.persistence.entity.Role;

/**
 * Principal de la peticion, sacado de los claims del JWT.
 *
 * @param usuario username (claim sub)
 * @param rol rol del usuario
 * @param miembroId id del Member vinculado; null para ADMIN o RECEPTIONIST sin miembro
 */
public record UsuarioAutenticado(String usuario, Role rol, Long miembroId) {
}
