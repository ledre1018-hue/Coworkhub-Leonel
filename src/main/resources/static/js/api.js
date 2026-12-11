/*
 * Cliente de la API REST (mismo origen, rutas relativas). Agrega Authorization: Bearer, lee el cuerpo de error unico
 * {"error","codigo","timestamp"} y, ante un 401, cierra la sesion y vuelve al login.
 */
(function () {
	'use strict';

	class ApiError extends Error {
		constructor(status, mensaje, codigo, timestamp) {
			super(mensaje);
			this.esApi = true;
			this.status = status;
			this.mensaje = mensaje;
			this.codigo = codigo;
			this.timestamp = timestamp;
		}
	}

	function construirUrl(ruta, params) {
		if (!params) {
			return ruta;
		}
		const query = new URLSearchParams();
		Object.keys(params).forEach((clave) => {
			let valor = params[clave];
			if (Array.isArray(valor)) {
				valor = valor.join(',');
			}
			if (valor !== undefined && valor !== null && valor !== '') {
				query.append(clave, valor);
			}
		});
		const texto = query.toString();
		return texto ? ruta + '?' + texto : ruta;
	}

	async function solicitar(metodo, ruta, opciones) {
		const o = opciones || {};
		const headers = { Accept: 'application/json' };
		if (o.body !== undefined) {
			headers['Content-Type'] = 'application/json';
		}
		const token = Sesion.token();
		if (token && !o.sinToken) {
			headers.Authorization = 'Bearer ' + token;
		}

		let respuesta;
		try {
			respuesta = await fetch(construirUrl(ruta, o.params), {
				method: metodo,
				headers,
				body: o.body !== undefined ? JSON.stringify(o.body) : undefined
			});
		} catch (e) {
			throw new ApiError(0, 'No se pudo conectar con el servidor. Revisa tu conexión.', 'SIN_CONEXION');
		}

		const texto = await respuesta.text();
		let datos = null;
		if (texto) {
			try {
				datos = JSON.parse(texto);
			} catch (e) {
				datos = null;
			}
		}

		if (respuesta.status === 401 && !o.sinToken) {
			// Token vencido, alterado o ausente: se limpia la sesion y se vuelve al login
			Sesion.cerrar();
			location.replace('index.html?sesion=expirada');
			throw new ApiError(401, (datos && datos.error) || 'Sesión no válida', (datos && datos.codigo) || 'NO_AUTENTICADO');
		}
		if (!respuesta.ok) {
			throw new ApiError(respuesta.status,
				(datos && datos.error) || 'Error ' + respuesta.status + ' al llamar a la API',
				(datos && datos.codigo) || 'HTTP_' + respuesta.status,
				datos && datos.timestamp);
		}
		return datos;
	}

	const Api = {
		get: (ruta, params) => solicitar('GET', ruta, { params }),
		post: (ruta, body, opciones) => solicitar('POST', ruta, Object.assign({ body }, opciones)),
		put: (ruta, body) => solicitar('PUT', ruta, { body }),
		patch: (ruta, body) => solicitar('PATCH', ruta, { body }),
		del: (ruta) => solicitar('DELETE', ruta, {}),
		/** POST sin cuerpo (acciones como /confirmar o /cancelar). */
		accion: (ruta) => solicitar('POST', ruta, {})
	};

	window.ApiError = ApiError;
	window.Api = Api;
}());
