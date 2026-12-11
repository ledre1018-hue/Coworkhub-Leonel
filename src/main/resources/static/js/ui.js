/*
 * Utilidades de interfaz. Todo el texto que viene de la API se inserta con textContent (nunca innerHTML) para evitar
 * XSS.
 */
(function () {
	'use strict';

	const formatoDinero = new Intl.NumberFormat('es-CO', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
	const formatoFechaHora = new Intl.DateTimeFormat('es-CO', {
		weekday: 'short', day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
	});
	const formatoFecha = new Intl.DateTimeFormat('es-CO', { day: 'numeric', month: 'short', year: 'numeric' });

	const UI = {};

	/** Crea un elemento. props: class, text, attrs (objeto), on (eventos), y cualquier propiedad DOM (value, type...). */
	UI.el = function (tag, props, ...hijos) {
		const nodo = document.createElement(tag);
		const p = props || {};
		Object.keys(p).forEach((clave) => {
			const valor = p[clave];
			if (valor === undefined || valor === null) {
				return;
			}
			if (clave === 'class') {
				nodo.className = valor;
			} else if (clave === 'text') {
				nodo.textContent = String(valor);
			} else if (clave === 'attrs') {
				Object.keys(valor).forEach((a) => {
					if (valor[a] !== undefined && valor[a] !== null && valor[a] !== false) {
						nodo.setAttribute(a, valor[a] === true ? '' : String(valor[a]));
					}
				});
			} else if (clave === 'on') {
				Object.keys(valor).forEach((evento) => nodo.addEventListener(evento, valor[evento]));
			} else if (clave === 'dataset') {
				Object.assign(nodo.dataset, valor);
			} else {
				nodo[clave] = valor;
			}
		});
		UI.agregar(nodo, hijos);
		return nodo;
	};

	/** Agrega hijos: nodos, textos (como texto plano), arreglos; ignora null/undefined/false. */
	UI.agregar = function (padre, hijos) {
		[].concat(hijos).flat(Infinity).forEach((h) => {
			if (h === null || h === undefined || h === false) {
				return;
			}
			padre.appendChild(h instanceof Node ? h : document.createTextNode(String(h)));
		});
		return padre;
	};

	UI.limpiar = function (nodo) {
		nodo.replaceChildren();
		return nodo;
	};

	UI.reemplazar = function (nodo, ...hijos) {
		nodo.replaceChildren();
		return UI.agregar(nodo, hijos);
	};

	// ------------------------------------------------------------ formato

	UI.dinero = function (valor) {
		if (valor === null || valor === undefined || valor === '') {
			return '—';
		}
		return '$ ' + formatoDinero.format(Number(valor));
	};

	UI.numero = function (valor) {
		return valor === null || valor === undefined ? '—' : formatoDinero.format(Number(valor));
	};

	/** "2030-06-04T10:00:00" (hora local del servidor) a texto legible. */
	UI.fechaHora = function (texto) {
		if (!texto) {
			return '—';
		}
		const fecha = new Date(texto);
		return isNaN(fecha) ? String(texto) : formatoFechaHora.format(fecha);
	};

	UI.fecha = function (texto) {
		if (!texto) {
			return '—';
		}
		const fecha = new Date(String(texto).length === 10 ? texto + 'T00:00:00' : texto);
		return isNaN(fecha) ? String(texto) : formatoFecha.format(fecha);
	};

	/** "07:00:00" o "2030-06-04T10:00:00" a "07:00". */
	UI.hora = function (texto) {
		if (!texto) {
			return '—';
		}
		const t = String(texto);
		const parte = t.includes('T') ? t.split('T')[1] : t;
		return parte.substring(0, 5);
	};

	UI.hoyISO = function () {
		const d = new Date();
		const mes = String(d.getMonth() + 1).padStart(2, '0');
		const dia = String(d.getDate()).padStart(2, '0');
		return d.getFullYear() + '-' + mes + '-' + dia;
	};

	UI.mesActual = function () {
		return UI.hoyISO().substring(0, 7);
	};

	UI.ESTADOS_RESERVA = {
		PENDING: 'Pendiente', CONFIRMED: 'Confirmada', COMPLETED: 'Completada', CANCELLED: 'Cancelada'
	};
	UI.ESTADOS_MIEMBRO = { ACTIVE: 'Activo', SUSPENDED: 'Suspendido' };
	UI.TIPOS_SALA = { MEETING_ROOM: 'Sala de reuniones', PRIVATE_OFFICE: 'Oficina privada', DESK: 'Escritorio' };
	UI.ROLES = { ADMIN: 'Administrador', RECEPTIONIST: 'Recepción', MEMBER: 'Miembro' };

	UI.insignia = function (estado, textos) {
		return UI.el('span', { class: 'insignia estado-' + estado, text: (textos && textos[estado]) || estado });
	};

	// ------------------------------------------------------------ mensajes

	/** Muestra un mensaje en el contenedor. tipo: exito | error | info. */
	UI.mensaje = function (contenedor, tipo, texto, codigo) {
		contenedor.className = 'mensaje mensaje-' + tipo;
		UI.reemplazar(contenedor, texto, codigo ? UI.el('span', { class: 'codigo-error', text: codigo }) : null);
		contenedor.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
	};

	/** Error de la API con su mensaje y su codigo (p. ej. RN-01); cualquier otro error con su texto. */
	UI.error = function (contenedor, error) {
		if (error && error.esApi) {
			UI.mensaje(contenedor, 'error', error.mensaje, error.codigo);
		} else {
			UI.mensaje(contenedor, 'error', (error && error.message) || 'Ocurrió un error inesperado');
		}
	};

	UI.exito = function (contenedor, texto) {
		UI.mensaje(contenedor, 'exito', texto);
	};

	UI.limpiarMensaje = function (contenedor) {
		contenedor.className = 'mensaje';
		UI.limpiar(contenedor);
	};

	UI.cajaMensaje = function () {
		return UI.el('div', { class: 'mensaje', attrs: { role: 'status', 'aria-live': 'polite' } });
	};

	UI.cargando = function (contenedor, texto) {
		UI.reemplazar(contenedor, UI.el('div', { class: 'cargando', text: texto || 'Cargando…' }));
	};

	// ------------------------------------------------------------ tablas

	/**
	 * columnas: [{ titulo, valor: fila => texto | Node, clase }]; filas: arreglo; vacio: texto si no hay filas.
	 */
	UI.tabla = function (columnas, filas, vacio) {
		const thead = UI.el('thead', null, UI.el('tr', null, columnas.map((c) => UI.el('th', { class: c.clase, text: c.titulo }))));
		const tbody = UI.el('tbody');
		if (!filas || filas.length === 0) {
			tbody.appendChild(UI.el('tr', null, UI.el('td', {
				class: 'sin-resultados', text: vacio || 'Sin resultados', attrs: { colspan: columnas.length }
			})));
		} else {
			filas.forEach((fila) => {
				tbody.appendChild(UI.el('tr', null, columnas.map((c) => UI.el('td', { class: c.clase }, c.valor(fila)))));
			});
		}
		return UI.el('div', { class: 'tabla-contenedor' }, UI.el('table', null, thead, tbody));
	};

	UI.datos = function (pares) {
		return UI.el('dl', { class: 'datos' }, pares.map(([titulo, valor]) =>
			UI.el('div', null, UI.el('dt', { text: titulo }), UI.el('dd', null, valor))));
	};

	UI.tarjeta = function (titulo, valor, clase) {
		return UI.el('div', { class: 'tarjeta ' + (clase || '') },
			UI.el('div', { class: 'titulo', text: titulo }), UI.el('div', { class: 'valor', text: valor }));
	};

	// ------------------------------------------------------------ botones y formularios

	UI.boton = function (texto, alClic, clase) {
		return UI.el('button', { type: 'button', class: 'boton ' + (clase || ''), text: texto, on: { click: alClic } });
	};

	/** Ejecuta la accion con el boton deshabilitado (evita dobles envios). */
	UI.conEnvio = async function (boton, accion) {
		if (boton.disabled) {
			return undefined;
		}
		const texto = boton.textContent;
		boton.disabled = true;
		boton.textContent = 'Enviando…';
		try {
			return await accion();
		} finally {
			boton.disabled = false;
			boton.textContent = texto;
		}
	};

	UI.campo = function (etiqueta, control, clase) {
		return UI.el('label', { class: 'campo ' + (clase || '') }, etiqueta, control);
	};

	UI.input = function (nombre, props) {
		return UI.el('input', Object.assign({ name: nombre, type: 'text' }, props || {}));
	};

	/** opciones: [{ valor, texto }]; vacia: texto de la opcion vacia (opcional). */
	UI.select = function (nombre, opciones, seleccionado, vacia) {
		const select = UI.el('select', { name: nombre });
		if (vacia !== undefined) {
			select.appendChild(UI.el('option', { value: '', text: vacia }));
		}
		opciones.forEach((o) => {
			select.appendChild(UI.el('option', {
				value: String(o.valor), text: o.texto, selected: String(o.valor) === String(seleccionado)
			}));
		});
		return select;
	};

	/** Checkboxes; devuelve el fieldset. Los marcados se leen con UI.marcados(fieldset). */
	UI.checks = function (titulo, opciones, marcados) {
		const sel = new Set((marcados || []).map(String));
		return UI.el('fieldset', { class: 'ancho-completo' }, UI.el('legend', { text: titulo }),
			UI.el('div', { class: 'lista-checks' }, opciones.length === 0 ? UI.el('span', { class: 'texto-suave', text: 'Sin opciones' }) : null,
				opciones.map((o) => UI.el('label', { class: 'campo campo-check' },
					UI.el('input', { type: 'checkbox', value: String(o.valor), checked: sel.has(String(o.valor)) }), o.texto))));
	};

	UI.marcados = function (fieldset) {
		return Array.from(fieldset.querySelectorAll('input[type=checkbox]:checked')).map((c) => Number(c.value));
	};

	// ------------------------------------------------------------ confirmacion

	/** Dialogo de confirmacion propio; devuelve una promesa con true si se acepta. */
	UI.confirmar = function (texto, textoAceptar) {
		return new Promise((resolver) => {
			const dialogo = UI.el('dialog', { class: 'confirmacion' });
			const cerrar = (resultado) => {
				dialogo.close();
				dialogo.remove();
				resolver(resultado);
			};
			UI.agregar(dialogo, [
				UI.el('h3', { text: 'Confirmar' }),
				UI.el('p', { text: texto }),
				UI.el('div', { class: 'grupo-botones' },
					UI.boton('Volver', () => cerrar(false), 'boton-secundario'),
					UI.boton(textoAceptar || 'Aceptar', () => cerrar(true), 'boton-peligro'))
			]);
			dialogo.addEventListener('cancel', (e) => {
				e.preventDefault();
				cerrar(false);
			});
			document.body.appendChild(dialogo);
			dialogo.showModal();
		});
	};

	window.UI = UI;
}());
