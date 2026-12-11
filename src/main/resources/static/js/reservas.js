/*
 * Reservas (RF-05). Personal (ADMIN, RECEPTIONIST): buscar por miembro, por sala y fecha o por estado; confirmar,
 * completar, cancelar; servicios; crear para un miembro. MEMBER: "Mis reservas" con su miembroId, detalle, servicios
 * (solo PENDING) y cancelar.
 */
(function () {
	'use strict';

	const opcionesEstado = Object.keys(UI.ESTADOS_RESERVA).map((k) => ({ valor: k, texto: UI.ESTADOS_RESERVA[k] }));

	function sumarHoras(hora, horas) {
		const [h, m] = hora.split(':').map(Number);
		const total = Math.min(h * 60 + m + horas * 60, 23 * 60 + 30);
		return String(Math.floor(total / 60)).padStart(2, '0') + ':' + String(total % 60).padStart(2, '0');
	}

	// ------------------------------------------------------------ formulario de nueva reserva

	/**
	 * Formulario de nueva reserva. prefill: { salaId, fecha, horaInicio, horaFin, asistentes }. alCrear(reserva) se
	 * llama con la reserva creada (201). Devuelve el nodo del panel.
	 */
	function formularioNueva(app, prefill, alCrear, alCancelar) {
		const p = prefill || {};
		const panel = UI.el('div', { class: 'panel' }, UI.el('h3', { text: 'Nueva reserva' }));
		const cuerpo = UI.el('div');
		const mensaje = UI.cajaMensaje();
		UI.agregar(panel, [mensaje, cuerpo]);
		UI.cargando(cuerpo, 'Cargando salas y servicios…');

		const esMiembro = app.perfil.rol === 'MEMBER';
		Promise.all([
			Api.get('api/salas'),
			Api.get('api/servicios-adicionales'),
			esMiembro ? Promise.resolve(null) : Api.get('api/miembros', { estado: 'ACTIVE' })
		]).then(([salas, servicios, miembros]) => {
			const activas = salas.filter((s) => s.activa);
			const sala = UI.select('salaId', activas.map((s) => ({
				valor: s.id, texto: s.nombre + ' · ' + s.sedeNombre + ' (cap. ' + s.capacidad + ', ' + UI.dinero(s.tarifaHora) + '/h)'
			})), p.salaId, 'Selecciona una sala…');
			const miembro = esMiembro
				? UI.input('miembro', { value: app.perfil.usuario + ' (tu cuenta)', disabled: true })
				: UI.select('miembroId', miembros.map((m) => ({ valor: m.id, texto: m.nombreCompleto + ' · ' + m.documento })), '', 'Selecciona un miembro…');
			const fecha = UI.input('fecha', { type: 'date', value: p.fecha || UI.hoyISO(), min: UI.hoyISO() });
			const horaInicio = UI.input('horaInicio', { type: 'time', step: 1800, value: p.horaInicio || '09:00' });
			const horaFin = UI.input('horaFin', { type: 'time', step: 1800, value: p.horaFin || sumarHoras(p.horaInicio || '09:00', 1) });
			const asistentes = UI.input('asistentes', { type: 'number', min: 1, step: 1, value: p.asistentes || 1 });
			const cantidades = servicios.map((s) => ({
				servicio: s,
				input: UI.input('servicio-' + s.id, { type: 'number', min: 0, step: 1, value: 0, attrs: { 'aria-label': 'Cantidad de ' + s.nombre } })
			}));
			const botonCrear = UI.el('button', { type: 'submit', class: 'boton', text: 'Crear reserva' });

			const form = UI.el('form', { class: 'formulario', attrs: { novalidate: true } },
				UI.campo('Sala', sala, 'ancho-completo'),
				UI.campo('Miembro', miembro),
				UI.campo('Fecha', fecha),
				UI.campo('Hora de inicio', horaInicio),
				UI.campo('Hora de fin', horaFin),
				UI.campo('Asistentes', asistentes),
				UI.el('fieldset', { class: 'ancho-completo' }, UI.el('legend', { text: 'Servicios adicionales (opcional)' }),
					UI.el('div', { class: 'lista-servicios' }, cantidades.map((c) => UI.el('label', { class: 'campo' },
						UI.el('span', null, c.servicio.nombre, ' ', UI.el('span', { class: 'texto-suave', text: '(' + UI.dinero(c.servicio.precioUnitario) + ')' })),
						c.input)))),
				UI.el('div', { class: 'acciones-formulario' }, botonCrear,
					alCancelar ? UI.boton('Cancelar', alCancelar, 'boton-secundario') : null));

			form.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.limpiarMensaje(mensaje);
				if (!fecha.value || !horaInicio.value || !horaFin.value) {
					UI.mensaje(mensaje, 'error', 'Indica la fecha y las horas de inicio y fin.', 'VALIDACION');
					return;
				}
				const cuerpoPeticion = {
					salaId: sala.value ? Number(sala.value) : null,
					miembroId: esMiembro ? app.perfil.miembroId : (miembro.value ? Number(miembro.value) : null),
					inicio: fecha.value + 'T' + horaInicio.value + ':00',
					fin: fecha.value + 'T' + horaFin.value + ':00',
					asistentes: asistentes.value ? Number(asistentes.value) : null,
					servicios: cantidades.filter((c) => Number(c.input.value) > 0)
						.map((c) => ({ servicioId: c.servicio.id, cantidad: Number(c.input.value) }))
				};
				UI.conEnvio(botonCrear, async () => {
					try {
						const reserva = await Api.post('api/reservas', cuerpoPeticion);
						alCrear(reserva);
					} catch (error) {
						UI.error(mensaje, error);
					}
				});
			});
			UI.reemplazar(cuerpo, form);
		}).catch((error) => {
			UI.limpiar(cuerpo);
			UI.error(mensaje, error);
		});
		return panel;
	}

	// ------------------------------------------------------------ detalle de una reserva

	/** Muestra el detalle (costos, servicios y acciones) en la zona. alCambiar() se llama tras cada cambio. */
	async function mostrarDetalle(zona, app, id, alCambiar, mensajeInicial) {
		const esPersonal = app.perfil.rol !== 'MEMBER';
		const mensaje = UI.cajaMensaje();
		UI.cargando(zona, 'Cargando reserva…');
		let reserva;
		let servicios;
		try {
			[reserva, servicios] = await Promise.all([Api.get('api/reservas/' + id), Api.get('api/servicios-adicionales')]);
		} catch (error) {
			UI.reemplazar(zona, mensaje);
			UI.error(mensaje, error);
			return;
		}

		const recargar = async (texto) => {
			await mostrarDetalle(zona, app, id, alCambiar, texto);
			if (alCambiar) {
				alCambiar();
			}
		};

		const accion = (ruta, texto, boton) => UI.conEnvio(boton, async () => {
			try {
				await Api.accion('api/reservas/' + id + '/' + ruta);
				await recargar(texto);
			} catch (error) {
				UI.error(mensaje, error);
			}
		});

		const pendiente = reserva.estado === 'PENDING';
		const acciones = UI.el('div', { class: 'grupo-botones' });
		if (esPersonal && pendiente) {
			acciones.appendChild(UI.boton('Confirmar', (e) => accion('confirmar', 'Reserva confirmada.', e.currentTarget)));
		}
		if (esPersonal && reserva.estado === 'CONFIRMED') {
			acciones.appendChild(UI.boton('Completar', (e) => accion('completar', 'Reserva completada.', e.currentTarget)));
		}
		if (pendiente || reserva.estado === 'CONFIRMED') {
			acciones.appendChild(UI.boton('Cancelar reserva', async (e) => {
				const boton = e.currentTarget;
				const ok = await UI.confirmar('¿Cancelar la reserva #' + reserva.id + '? Con menos de 24 h de anticipación se cobra el 50 % del costo de sala; con menos de 2 h no se puede cancelar.', 'Cancelar reserva');
				if (ok) {
					await accion('cancelar', 'Reserva cancelada.', boton);
				}
			}, 'boton-peligro'));
		}

		const columnasServicios = [
			{ titulo: 'Servicio', valor: (s) => s.nombre },
			{ titulo: 'Cantidad', valor: (s) => String(s.cantidad), clase: 'numero' },
			{ titulo: 'Precio aplicado', valor: (s) => UI.dinero(s.precioAplicado), clase: 'numero' },
			{ titulo: 'Subtotal', valor: (s) => UI.dinero(s.subtotal), clase: 'numero' }
		];
		if (pendiente) {
			columnasServicios.push({
				titulo: '',
				valor: (s) => UI.boton('Quitar', (e) => UI.conEnvio(e.currentTarget, async () => {
					try {
						await Api.del('api/reservas/' + id + '/servicios/' + s.servicioId);
						await recargar('Servicio quitado.');
					} catch (error) {
						UI.error(mensaje, error);
					}
				}), 'boton-peligro boton-pequeno')
			});
		}

		let formServicio = null;
		if (pendiente) {
			const servicio = UI.select('servicioId', servicios.map((s) => ({ valor: s.id, texto: s.nombre + ' (' + UI.dinero(s.precioUnitario) + ')' })), '', 'Selecciona…');
			const cantidad = UI.input('cantidad', { type: 'number', min: 1, step: 1, value: 1 });
			const botonAgregar = UI.el('button', { type: 'submit', class: 'boton boton-secundario', text: 'Agregar servicio' });
			formServicio = UI.el('form', { class: 'formulario', attrs: { novalidate: true } },
				UI.campo('Servicio', servicio), UI.campo('Cantidad', cantidad),
				UI.el('div', { class: 'acciones-formulario' }, botonAgregar));
			formServicio.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.conEnvio(botonAgregar, async () => {
					try {
						await Api.post('api/reservas/' + id + '/servicios', {
							servicioId: servicio.value ? Number(servicio.value) : null,
							cantidad: cantidad.value ? Number(cantidad.value) : null
						});
						await recargar('Servicio agregado.');
					} catch (error) {
						UI.error(mensaje, error);
					}
				});
			});
		}

		UI.reemplazar(zona, UI.el('div', { class: 'panel' },
			UI.el('div', { class: 'encabezado-panel' },
				UI.el('h3', null, 'Reserva #' + reserva.id + ' ', UI.insignia(reserva.estado, UI.ESTADOS_RESERVA)),
				acciones),
			mensaje,
			UI.datos([
				['Sala', reserva.salaNombre],
				['Miembro', reserva.miembroNombre],
				['Inicio', UI.fechaHora(reserva.inicio)],
				['Fin', UI.fechaHora(reserva.fin)],
				['Asistentes', String(reserva.asistentes)]
			]),
			UI.el('div', { class: 'costos' },
				UI.tarjeta('Costo de sala', UI.dinero(reserva.costoSala)),
				UI.tarjeta('Servicios', UI.dinero(reserva.costoServicios)),
				UI.tarjeta('Total', UI.dinero(reserva.costoTotal), 'total'),
				UI.tarjeta('Cargo de cancelación', UI.dinero(reserva.cargoCancelacion))),
			UI.el('h3', { text: 'Servicios adicionales' }),
			UI.tabla(columnasServicios, reserva.servicios, 'La reserva no tiene servicios adicionales.'),
			pendiente
				? UI.el('div', { class: 'separado' }, formServicio)
				: UI.el('p', { class: 'texto-suave', text: 'Los servicios solo se pueden cambiar mientras la reserva está pendiente.' })));
		if (mensajeInicial) {
			UI.exito(mensaje, mensajeInicial);
		}
	}

	// ------------------------------------------------------------ tabla de reservas

	function tablaReservas(reservas, esPersonal, alVer) {
		const columnas = [
			{ titulo: '#', valor: (r) => String(r.id) },
			{ titulo: 'Sala', valor: (r) => r.salaNombre }
		];
		if (esPersonal) {
			columnas.push({ titulo: 'Miembro', valor: (r) => r.miembroNombre });
		}
		columnas.push(
			{ titulo: 'Inicio', valor: (r) => UI.fechaHora(r.inicio) },
			{ titulo: 'Fin', valor: (r) => UI.hora(r.fin) },
			{ titulo: 'Estado', valor: (r) => UI.insignia(r.estado, UI.ESTADOS_RESERVA) },
			{ titulo: 'Total', valor: (r) => UI.dinero(r.costoTotal), clase: 'numero' },
			{ titulo: 'Cargo cancelación', valor: (r) => UI.dinero(r.cargoCancelacion), clase: 'numero' },
			{ titulo: '', valor: (r) => UI.boton('Ver detalle', () => alVer(r.id), 'boton-secundario boton-pequeno') });
		return UI.tabla(columnas, reservas, 'No hay reservas para este filtro.');
	}

	// ------------------------------------------------------------ vistas por rol

	function renderPersonal(contenedor, app) {
		const mensaje = UI.cajaMensaje();
		const zonaNueva = UI.el('div');
		const zonaDetalle = UI.el('div');
		const zonaTabla = UI.el('div');

		const modo = UI.select('modo', [
			{ valor: 'estado', texto: 'Estado' },
			{ valor: 'miembro', texto: 'Miembro' },
			{ valor: 'sala', texto: 'Sala y fecha' }
		], 'estado');
		const estado = UI.select('estado', opcionesEstado, 'PENDING');
		const miembro = UI.select('miembroId', [], '', 'Cargando…');
		const sala = UI.select('salaId', [], '', 'Cargando…');
		const fecha = UI.input('fecha', { type: 'date', value: UI.hoyISO() });
		const campoEstado = UI.campo('Estado', estado);
		const campoMiembro = UI.campo('Miembro', miembro);
		const campoSala = UI.campo('Sala', sala);
		const campoFecha = UI.campo('Fecha', fecha);
		const botonBuscar = UI.el('button', { type: 'submit', class: 'boton', text: 'Buscar' });
		const filtros = UI.el('form', { class: 'formulario' },
			UI.campo('Buscar por', modo), campoEstado, campoMiembro, campoSala, campoFecha,
			UI.el('div', { class: 'acciones-formulario' }, botonBuscar));

		const actualizarCampos = () => {
			campoEstado.classList.toggle('oculto', modo.value !== 'estado');
			campoMiembro.classList.toggle('oculto', modo.value !== 'miembro');
			campoSala.classList.toggle('oculto', modo.value !== 'sala');
			campoFecha.classList.toggle('oculto', modo.value !== 'sala');
		};
		modo.addEventListener('change', actualizarCampos);
		actualizarCampos();

		Promise.all([Api.get('api/miembros'), Api.get('api/salas')]).then(([miembros, salas]) => {
			UI.reemplazar(miembro, UI.el('option', { value: '', text: 'Selecciona…' }),
				miembros.map((m) => UI.el('option', { value: String(m.id), text: m.nombreCompleto + ' · ' + m.documento })));
			UI.reemplazar(sala, UI.el('option', { value: '', text: 'Selecciona…' }),
				salas.map((s) => UI.el('option', { value: String(s.id), text: s.nombre + ' · ' + s.sedeNombre })));
		}).catch((error) => UI.error(mensaje, error));

		const verDetalle = (id) => {
			UI.limpiar(zonaNueva);
			mostrarDetalle(zonaDetalle, app, id, buscar);
			zonaDetalle.scrollIntoView({ behavior: 'smooth', block: 'start' });
		};

		const buscar = async () => {
			const params = {};
			if (modo.value === 'estado') {
				params.estado = estado.value;
			} else if (modo.value === 'miembro') {
				params.miembroId = miembro.value;
			} else {
				params.salaId = sala.value;
				params.fecha = fecha.value;
			}
			UI.cargando(zonaTabla);
			try {
				const reservas = await Api.get('api/reservas', params);
				UI.reemplazar(zonaTabla, tablaReservas(reservas, true, verDetalle));
			} catch (error) {
				UI.limpiar(zonaTabla);
				UI.error(mensaje, error);
			}
		};

		filtros.addEventListener('submit', (evento) => {
			evento.preventDefault();
			UI.limpiarMensaje(mensaje);
			UI.conEnvio(botonBuscar, buscar);
		});

		const nueva = () => {
			UI.limpiar(zonaDetalle);
			UI.reemplazar(zonaNueva, formularioNueva(app, null, (reserva) => {
				UI.limpiar(zonaNueva);
				mostrarDetalle(zonaDetalle, app, reserva.id, buscar, 'Reserva #' + reserva.id + ' creada en estado pendiente.');
			}, () => UI.limpiar(zonaNueva)));
		};

		UI.reemplazar(contenedor, UI.el('section', { class: 'panel' },
			UI.el('div', { class: 'encabezado-panel' }, UI.el('h2', { text: 'Reservas' }), UI.boton('Nueva reserva', nueva)),
			filtros, mensaje), zonaNueva, zonaDetalle, UI.el('section', { class: 'panel' }, zonaTabla));
		buscar();
	}

	function renderMiembro(contenedor, app) {
		const mensaje = UI.cajaMensaje();
		const zonaNueva = UI.el('div');
		const zonaDetalle = UI.el('div');
		const zonaTabla = UI.el('div');

		const verDetalle = (id) => {
			UI.limpiar(zonaNueva);
			mostrarDetalle(zonaDetalle, app, id, cargar);
			zonaDetalle.scrollIntoView({ behavior: 'smooth', block: 'start' });
		};

		const cargar = async () => {
			UI.cargando(zonaTabla);
			try {
				const reservas = await Api.get('api/reservas', { miembroId: app.perfil.miembroId });
				UI.reemplazar(zonaTabla, tablaReservas(reservas, false, verDetalle));
			} catch (error) {
				UI.limpiar(zonaTabla);
				UI.error(mensaje, error);
			}
		};

		const nueva = () => {
			UI.limpiar(zonaDetalle);
			UI.reemplazar(zonaNueva, formularioNueva(app, null, (reserva) => {
				UI.limpiar(zonaNueva);
				mostrarDetalle(zonaDetalle, app, reserva.id, cargar, 'Reserva #' + reserva.id + ' creada en estado pendiente.');
				cargar();
			}, () => UI.limpiar(zonaNueva)));
		};

		UI.reemplazar(contenedor, UI.el('section', { class: 'panel' },
			UI.el('div', { class: 'encabezado-panel' }, UI.el('h2', { text: 'Mis reservas' }), UI.boton('Nueva reserva', nueva)),
			mensaje), zonaNueva, zonaDetalle, UI.el('section', { class: 'panel' }, zonaTabla));
		cargar();
	}

	const Reservas = {
		render(contenedor, app) {
			if (app.perfil.rol === 'MEMBER') {
				renderMiembro(contenedor, app);
			} else {
				renderPersonal(contenedor, app);
			}
		},
		formularioNueva,
		mostrarDetalle
	};

	window.Reservas = Reservas;
}());
