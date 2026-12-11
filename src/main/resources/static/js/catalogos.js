/*
 * Catalogos (RF-01): sedes, salas, equipamientos, servicios adicionales y planes.
 * ADMIN: alta, edicion y baja. RECEPTIONIST y MEMBER: solo lectura.
 */
(function () {
	'use strict';

	const opcionesTipoSala = Object.keys(UI.TIPOS_SALA).map((k) => ({ valor: k, texto: UI.TIPOS_SALA[k] }));

	/**
	 * Configuracion de cada catalogo. campos: { nombre, etiqueta, tipo: text|time|entero|decimal|tipoSala|sede|
	 * equipamientos|activa, min, max, paso }.
	 */
	const RECURSOS = [
		{
			clave: 'sedes', titulo: 'Sedes', singular: 'la sede', ruta: 'api/sedes',
			columnas: [
				{ titulo: 'Nombre', valor: (s) => s.nombre },
				{ titulo: 'Ciudad', valor: (s) => s.ciudad },
				{ titulo: 'Dirección', valor: (s) => s.direccion },
				{ titulo: 'Horario', valor: (s) => UI.hora(s.horaApertura) + ' – ' + UI.hora(s.horaCierre) }
			],
			campos: [
				{ nombre: 'nombre', etiqueta: 'Nombre', tipo: 'text', max: 100 },
				{ nombre: 'ciudad', etiqueta: 'Ciudad', tipo: 'text', max: 100 },
				{ nombre: 'direccion', etiqueta: 'Dirección', tipo: 'text', max: 200 },
				{ nombre: 'horaApertura', etiqueta: 'Hora de apertura', tipo: 'time' },
				{ nombre: 'horaCierre', etiqueta: 'Hora de cierre', tipo: 'time' }
			],
			aFormulario: (s) => ({ ...s, horaApertura: UI.hora(s.horaApertura), horaCierre: UI.hora(s.horaCierre) })
		},
		{
			clave: 'salas', titulo: 'Salas', singular: 'la sala', ruta: 'api/salas', filtroSede: true,
			columnas: [
				{ titulo: 'Nombre', valor: (s) => s.nombre },
				{ titulo: 'Tipo', valor: (s) => UI.TIPOS_SALA[s.tipo] || s.tipo },
				{ titulo: 'Capacidad', valor: (s) => String(s.capacidad), clase: 'numero' },
				{ titulo: 'Tarifa / hora', valor: (s) => UI.dinero(s.tarifaHora), clase: 'numero' },
				{ titulo: 'Sede', valor: (s) => s.sedeNombre },
				{ titulo: 'Equipamiento', valor: (s) => s.equipamientos.map((e) => e.nombre).join(', ') || '—' },
				{ titulo: 'Estado', valor: (s) => UI.insignia(s.activa ? 'activa' : 'inactiva', { activa: 'Activa', inactiva: 'Inactiva' }) }
			],
			campos: [
				{ nombre: 'nombre', etiqueta: 'Nombre', tipo: 'text', max: 100 },
				{ nombre: 'tipo', etiqueta: 'Tipo', tipo: 'tipoSala' },
				{ nombre: 'capacidad', etiqueta: 'Capacidad', tipo: 'entero', min: 1 },
				{ nombre: 'tarifaHora', etiqueta: 'Tarifa por hora', tipo: 'decimal', min: 0.01 },
				{ nombre: 'sedeId', etiqueta: 'Sede', tipo: 'sede' },
				{ nombre: 'activa', etiqueta: 'Sala activa', tipo: 'activa' },
				{ nombre: 'equipamientoIds', etiqueta: 'Equipamiento', tipo: 'equipamientos' }
			],
			aFormulario: (s) => ({ ...s, equipamientoIds: s.equipamientos.map((e) => e.id) })
		},
		{
			clave: 'equipamientos', titulo: 'Equipamientos', singular: 'el equipamiento', ruta: 'api/equipamientos',
			columnas: [{ titulo: 'Nombre', valor: (e) => e.nombre }],
			campos: [{ nombre: 'nombre', etiqueta: 'Nombre', tipo: 'text', max: 100 }]
		},
		{
			clave: 'servicios', titulo: 'Servicios adicionales', singular: 'el servicio', ruta: 'api/servicios-adicionales',
			columnas: [
				{ titulo: 'Nombre', valor: (s) => s.nombre },
				{ titulo: 'Precio unitario', valor: (s) => UI.dinero(s.precioUnitario), clase: 'numero' }
			],
			campos: [
				{ nombre: 'nombre', etiqueta: 'Nombre', tipo: 'text', max: 100 },
				{ nombre: 'precioUnitario', etiqueta: 'Precio unitario', tipo: 'decimal', min: 0.01 }
			]
		},
		{
			clave: 'planes', titulo: 'Planes', singular: 'el plan', ruta: 'api/planes',
			columnas: [
				{ titulo: 'Nombre', valor: (p) => p.nombre },
				{ titulo: 'Horas incluidas / mes', valor: (p) => String(p.horasIncluidasMes), clase: 'numero' },
				{ titulo: 'Descuento en exceso', valor: (p) => UI.numero(p.descuentoExcedente) + ' %', clase: 'numero' },
				{ titulo: 'Máx. reservas activas', valor: (p) => String(p.maxReservasActivas), clase: 'numero' }
			],
			campos: [
				{ nombre: 'nombre', etiqueta: 'Nombre', tipo: 'text', max: 100 },
				{ nombre: 'horasIncluidasMes', etiqueta: 'Horas incluidas por mes', tipo: 'entero', min: 0 },
				{ nombre: 'descuentoExcedente', etiqueta: 'Descuento en exceso (%)', tipo: 'decimal', min: 0, max: 100 },
				{ nombre: 'maxReservasActivas', etiqueta: 'Máximo de reservas activas', tipo: 'entero', min: 1 }
			]
		}
	];

	// ------------------------------------------------------------ formulario generico

	/** Construye los controles de un catalogo. auxiliares: { sedes, equipamientos } para los selects. */
	function construirFormulario(recurso, valores, auxiliares) {
		const v = valores || {};
		const lectores = {};
		const controles = recurso.campos.map((c) => {
			const actual = v[c.nombre];
			switch (c.tipo) {
				case 'tipoSala': {
					const sel = UI.select(c.nombre, opcionesTipoSala, actual, 'Selecciona…');
					lectores[c.nombre] = () => sel.value || null;
					return UI.campo(c.etiqueta, sel);
				}
				case 'sede': {
					const sel = UI.select(c.nombre, auxiliares.sedes.map((s) => ({ valor: s.id, texto: s.nombre })), actual, 'Selecciona…');
					lectores[c.nombre] = () => (sel.value ? Number(sel.value) : null);
					return UI.campo(c.etiqueta, sel);
				}
				case 'activa': {
					const check = UI.el('input', { type: 'checkbox', name: c.nombre, checked: actual === undefined ? true : Boolean(actual) });
					lectores[c.nombre] = () => check.checked;
					return UI.el('label', { class: 'campo campo-check' }, check, c.etiqueta);
				}
				case 'equipamientos': {
					const fs = UI.checks(c.etiqueta, auxiliares.equipamientos.map((e) => ({ valor: e.id, texto: e.nombre })), actual);
					lectores[c.nombre] = () => UI.marcados(fs);
					return fs;
				}
				default: {
					const props = { value: actual === undefined || actual === null ? '' : String(actual), required: true };
					if (c.tipo === 'time') {
						props.type = 'time';
					} else if (c.tipo === 'entero' || c.tipo === 'decimal') {
						props.type = 'number';
						props.step = c.tipo === 'entero' ? '1' : '0.01';
						props.min = c.min;
						props.max = c.max;
					} else {
						props.maxLength = c.max;
					}
					const input = UI.input(c.nombre, props);
					lectores[c.nombre] = () => {
						const texto = input.value.trim();
						if (texto === '') {
							return null;
						}
						return c.tipo === 'entero' || c.tipo === 'decimal' ? Number(texto) : texto;
					};
					return UI.campo(c.etiqueta, input);
				}
			}
		});
		const leer = () => {
			const datos = {};
			Object.keys(lectores).forEach((k) => {
				datos[k] = lectores[k]();
			});
			return datos;
		};
		return { controles, leer };
	}

	// ------------------------------------------------------------ vista de un catalogo

	async function mostrarRecurso(recurso, contenedor, esAdmin) {
		const mensaje = UI.cajaMensaje();
		const zonaFormulario = UI.el('div');
		const zonaTabla = UI.el('div');
		const filtro = recurso.filtroSede ? UI.select('sedeId', [], '', 'Todas las sedes') : null;

		const cargarTabla = async () => {
			UI.cargando(zonaTabla);
			try {
				const filas = await Api.get(recurso.ruta, filtro ? { sedeId: filtro.value } : undefined);
				const columnas = recurso.columnas.slice();
				if (esAdmin) {
					columnas.push({
						titulo: 'Acciones',
						valor: (fila) => UI.el('div', { class: 'grupo-botones' },
							UI.boton('Editar', () => abrirFormulario(fila), 'boton-secundario boton-pequeno'),
							UI.boton('Eliminar', (e) => eliminar(fila, e.currentTarget), 'boton-peligro boton-pequeno'))
					});
				}
				UI.reemplazar(zonaTabla, UI.tabla(columnas, filas, 'No hay ' + recurso.titulo.toLowerCase() + ' registrados.'));
			} catch (error) {
				UI.limpiar(zonaTabla);
				UI.error(mensaje, error);
			}
		};

		const auxiliares = async () => {
			if (recurso.clave !== 'salas') {
				return {};
			}
			const [sedes, equipamientos] = await Promise.all([Api.get('api/sedes'), Api.get('api/equipamientos')]);
			return { sedes, equipamientos };
		};

		const abrirFormulario = async (fila) => {
			UI.limpiarMensaje(mensaje);
			UI.cargando(zonaFormulario, 'Preparando formulario…');
			let aux;
			try {
				aux = await auxiliares();
			} catch (error) {
				UI.limpiar(zonaFormulario);
				UI.error(mensaje, error);
				return;
			}
			const valores = fila ? (recurso.aFormulario ? recurso.aFormulario(fila) : fila) : null;
			const { controles, leer } = construirFormulario(recurso, valores, aux);
			const botonGuardar = UI.el('button', { type: 'submit', class: 'boton', text: fila ? 'Guardar cambios' : 'Crear' });
			const form = UI.el('form', { class: 'formulario', attrs: { novalidate: true } },
				controles,
				UI.el('div', { class: 'acciones-formulario' }, botonGuardar,
					UI.boton('Cancelar', () => UI.limpiar(zonaFormulario), 'boton-secundario')));
			form.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.conEnvio(botonGuardar, async () => {
					try {
						if (fila) {
							await Api.put(recurso.ruta + '/' + fila.id, leer());
						} else {
							await Api.post(recurso.ruta, leer());
						}
						UI.limpiar(zonaFormulario);
						UI.exito(mensaje, fila ? 'Cambios guardados.' : 'Registro creado.');
						await cargarTabla();
					} catch (error) {
						UI.error(mensaje, error);
					}
				});
			});
			UI.reemplazar(zonaFormulario, UI.el('div', { class: 'panel' },
				UI.el('h3', { text: (fila ? 'Editar ' : 'Nuevo: ') + recurso.singular }), form));
		};

		const eliminar = async (fila, boton) => {
			const confirmado = await UI.confirmar('¿Eliminar ' + recurso.singular + ' "' + fila.nombre + '"? Esta acción no se puede deshacer.', 'Eliminar');
			if (!confirmado) {
				return;
			}
			await UI.conEnvio(boton, async () => {
				try {
					await Api.del(recurso.ruta + '/' + fila.id);
					UI.exito(mensaje, 'Registro eliminado.');
					await cargarTabla();
				} catch (error) {
					UI.error(mensaje, error);
				}
			});
		};

		const encabezado = UI.el('div', { class: 'encabezado-panel' },
			UI.el('h3', { text: recurso.titulo }),
			UI.el('div', { class: 'grupo-botones' },
				filtro,
				esAdmin ? UI.boton('Nuevo', () => abrirFormulario(null)) : null));
		UI.reemplazar(contenedor, encabezado, mensaje, zonaFormulario, zonaTabla);

		if (filtro) {
			filtro.addEventListener('change', cargarTabla);
			Api.get('api/sedes').then((sedes) => {
				sedes.forEach((s) => filtro.appendChild(UI.el('option', { value: String(s.id), text: s.nombre })));
			}).catch((error) => UI.error(mensaje, error));
		}
		await cargarTabla();
	}

	const Catalogos = {
		render(contenedor, app) {
			const esAdmin = app.perfil.rol === 'ADMIN';
			const cuerpo = UI.el('div');
			const botones = RECURSOS.map((r) => UI.el('button', { type: 'button', text: r.titulo, dataset: { clave: r.clave } }));
			const pestanas = UI.el('div', { class: 'pestanas', attrs: { role: 'tablist' } }, botones);
			const seleccionar = (clave) => {
				botones.forEach((b) => b.classList.toggle('activo', b.dataset.clave === clave));
				mostrarRecurso(RECURSOS.find((r) => r.clave === clave), cuerpo, esAdmin);
			};
			botones.forEach((b) => b.addEventListener('click', () => seleccionar(b.dataset.clave)));
			UI.reemplazar(contenedor, UI.el('section', { class: 'panel' },
				UI.el('div', { class: 'encabezado-panel' }, UI.el('h2', { text: 'Catálogos' }),
					esAdmin ? null : UI.el('span', { class: 'texto-suave', text: 'Solo lectura' })),
				pestanas, cuerpo));
			seleccionar(RECURSOS[0].clave);
		}
	};

	window.Catalogos = Catalogos;
}());
