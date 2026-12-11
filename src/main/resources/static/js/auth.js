/* Sesion en sessionStorage (token y perfil) y pagina de login. */
(function () {
	'use strict';

	const CLAVE_TOKEN = 'coworkhub.token';
	const CLAVE_PERFIL = 'coworkhub.perfil';

	const Sesion = {
		token() {
			return sessionStorage.getItem(CLAVE_TOKEN);
		},
		perfil() {
			try {
				return JSON.parse(sessionStorage.getItem(CLAVE_PERFIL));
			} catch (e) {
				return null;
			}
		},
		guardarToken(token) {
			sessionStorage.setItem(CLAVE_TOKEN, token);
		},
		guardarPerfil(perfil) {
			sessionStorage.setItem(CLAVE_PERFIL, JSON.stringify(perfil));
		},
		cerrar() {
			sessionStorage.removeItem(CLAVE_TOKEN);
			sessionStorage.removeItem(CLAVE_PERFIL);
		}
	};

	const Auth = {
		/** Login: POST /auth/login, guarda el token, luego GET /auth/perfil y va a app.html. */
		async ingresar(usuario, clave) {
			const respuesta = await Api.post('auth/login', { username: usuario, password: clave }, { sinToken: true });
			Sesion.guardarToken(respuesta.token);
			try {
				Sesion.guardarPerfil(await Api.get('auth/perfil'));
			} catch (e) {
				Sesion.cerrar();
				throw e;
			}
		},

		salir() {
			Sesion.cerrar();
			location.replace('index.html');
		},

		iniciarPaginaLogin() {
			if (Sesion.token() && Sesion.perfil()) {
				location.replace('app.html');
				return;
			}
			const form = document.getElementById('form-login');
			const mensaje = document.getElementById('mensaje-login');
			const boton = document.getElementById('boton-login');
			if (new URLSearchParams(location.search).get('sesion') === 'expirada') {
				UI.mensaje(mensaje, 'info', 'Tu sesión expiró o no es válida. Inicia sesión de nuevo.');
			}
			document.getElementById('usuario').focus();
			form.addEventListener('submit', (evento) => {
				evento.preventDefault();
				const usuario = form.username.value.trim();
				const clave = form.password.value;
				if (!usuario || !clave) {
					UI.mensaje(mensaje, 'error', 'Escribe el usuario y la contraseña.');
					return;
				}
				UI.limpiarMensaje(mensaje);
				UI.conEnvio(boton, async () => {
					try {
						await Auth.ingresar(usuario, clave);
						location.replace('app.html');
					} catch (error) {
						UI.error(mensaje, error);
					}
				});
			});
		}
	};

	window.Sesion = Sesion;
	window.Auth = Auth;
}());
