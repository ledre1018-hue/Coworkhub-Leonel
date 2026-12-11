/*
 * Disponibilidad (RF-04), para todos los roles: sede, fecha, hora inicio/fin, capacidad minima y equipamientos
 * opcionales. Sobre cada sala libre, "Reservar" abre el formulario de nueva reserva con esos datos.
 */
(function () {
	'use strict';

	const Disponibilidad = {
		render(contenedor, app) {
			const mensaje = UI.cajaMensaje();
			const zonaReserva = UI.el('div');
			const zonaTabla = UI.el('div', null, UI.el('p', { class: 'texto-suave', text: 'Elige los criterios y pulsa "Buscar".' }));

			const sede = UI.select('sedeId', [], '', 'Cargando…');
			const fecha = UI.input('fecha', { type: 'date', value: UI.hoyISO(), min: UI.hoyISO() });
			const horaInicio = UI.input('horaInicio', { type: 'time', step: 1800, value: '09:00' });
			const horaFin = UI.input('horaFin', { type: 'time', step: 1800, value: '10:00' });
			const capacidad = UI.input('capacidadMinima', { type: 'number', min: 1, step: 1, placeholder: 'Opcional' });
			const zonaEquipos = UI.el('div', { class: 'ancho-completo' });
			let equipos = null;
			const botonBuscar = UI.el('button', { type: 'submit', class: 'boton', text: 'Buscar' });
			const form = UI.el('form', { class: 'formulario', attrs: { novalidate: true } },
				UI.campo('Sede', sede), UI.campo('Fecha', fecha), UI.campo('Hora de inicio', horaInicio),
				UI.campo('Hora de fin', horaFin), UI.campo('Capacidad mínima', capacidad), zonaEquipos,
				UI.el('div', { class: 'acciones-formulario' }, botonBuscar));

			Promise.all([Api.get('api/sedes'), Api.get('api/equipamientos')]).then(([sedes, equipamientos]) => {
				UI.reemplazar(sede, UI.el('option', { value: '', text: 'Selecciona una sede…' }),
					sedes.map((s) => UI.el('option', {
						value: String(s.id), text: s.nombre + ' (' + s.ciudad + ', ' + UI.hora(s.horaApertura) + '–' + UI.hora(s.horaCierre) + ')'
					})));
				if (sedes.length === 1) {
					sede.value = String(sedes[0].id);
				}
				equipos = UI.checks('Equipamiento requerido (opcional)', equipamientos.map((e) => ({ valor: e.id, texto: e.nombre })));
				UI.reemplazar(zonaEquipos, equipos);
			}).catch((error) => UI.error(mensaje, error));

			const reservar = (sala, criterios) => {
				UI.reemplazar(zonaReserva, Reservas.formularioNueva(app, {
					salaId: sala.id,
					fecha: criterios.fecha,
					horaInicio: criterios.horaInicio,
					horaFin: criterios.horaFin,
					asistentes: criterios.capacidadMinima
				}, (reserva) => {
					Reservas.mostrarDetalle(zonaReserva, app, reserva.id, null,
						'Reserva #' + reserva.id + ' creada en estado pendiente.');
				}, () => UI.limpiar(zonaReserva)));
				zonaReserva.scrollIntoView({ behavior: 'smooth', block: 'start' });
			};

			form.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.limpiarMensaje(mensaje);
				const criterios = {
					sedeId: sede.value,
					fecha: fecha.value,
					horaInicio: horaInicio.value,
					horaFin: horaFin.value,
					capacidadMinima: capacidad.value,
					equipamientoIds: equipos ? UI.marcados(equipos) : []
				};
				if (!criterios.sedeId || !criterios.fecha || !criterios.horaInicio || !criterios.horaFin) {
					UI.mensaje(mensaje, 'error', 'Indica la sede, la fecha y las horas de inicio y fin.', 'VALIDACION');
					return;
				}
				UI.conEnvio(botonBuscar, async () => {
					UI.cargando(zonaTabla, 'Buscando salas libres…');
					try {
						const salas = await Api.get('api/disponibilidad', criterios);
						UI.reemplazar(zonaTabla,
							UI.el('p', { class: 'texto-suave', text: salas.length + ' sala(s) libre(s) el ' + UI.fecha(criterios.fecha) + ' de ' + criterios.horaInicio + ' a ' + criterios.horaFin + '.' }),
							UI.tabla([
								{ titulo: 'Sala', valor: (s) => s.nombre },
								{ titulo: 'Tipo', valor: (s) => UI.TIPOS_SALA[s.tipo] || s.tipo },
								{ titulo: 'Capacidad', valor: (s) => String(s.capacidad), clase: 'numero' },
								{ titulo: 'Tarifa / hora', valor: (s) => UI.dinero(s.tarifaHora), clase: 'numero' },
								{ titulo: 'Equipamiento', valor: (s) => s.equipamientos.map((e) => e.nombre).join(', ') || '—' },
								{ titulo: '', valor: (s) => UI.boton('Reservar', () => reservar(s, criterios), 'boton-pequeno') }
							], salas, 'No hay salas libres con esos criterios.'));
					} catch (error) {
						UI.limpiar(zonaTabla);
						UI.error(mensaje, error);
					}
				});
			});

			UI.reemplazar(contenedor,
				UI.el('section', { class: 'panel' }, UI.el('h2', { text: 'Disponibilidad' }), form, mensaje),
				zonaReserva,
				UI.el('section', { class: 'panel' }, UI.el('h3', { text: 'Salas libres' }), zonaTabla));
		}
	};

	window.Disponibilidad = Disponibilidad;
}());
