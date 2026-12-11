/**
 * Seguridad: autenticacion con JWT (HS256, Nimbus JOSE+JWT), filtro Bearer, respuestas 401/403 con el cuerpo de error
 * unico y las expresiones de permisos (RN-13) que usan los @PreAuthorize de los controladores.
 */
package com.coworkhub.config.security;
