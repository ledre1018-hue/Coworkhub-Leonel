/* Mi consumo (RF-06), para MEMBER: GET /api/miembros/{id}/consumo?mes=yyyy-MM con selector de mes. */
(function () {
	'use strict';

	const Consumo = {
		render(contenedor, app) {
			const mensaje = UI.cajaMensaje();
			const zona = UI.el('div');
			const mes = UI.input('mes', { type: 'month', value: UI.mesActual() });
			const boton = UI.el('button', { type: 'submit', class: 'boton', text: 'Consultar' });
			const form = UI.el('form', { class: 'formulario' }, UI.campo('Mes', mes),
				UI.el('div', { class: 'acciones-formulario' }, boton));

			const cargar = async () => {
				UI.limpiarMensaje(mensaje);
				if (!mes.value) {
					UI.mensaje(mensaje, 'error', 'Elige un mes.', 'VALIDACION');
					return;
				}
				UI.cargando(zona);
				try {
					const c = await Api.get('api/miembros/' + app.perfil.miembroId + '/consumo', { mes: mes.value });
					UI.reemplazar(zona,
						UI.el('p', { class: 'texto-suave', text: 'Consumo de ' + c.mes + ' (' + c.cantidadReservas + ' reserva(s)).' }),
						UI.el('div', { class: 'tarjetas' },
							UI.tarjeta('Horas incluidas en el plan', String(c.horasIncluidas)),
							UI.tarjeta('Horas consumidas', UI.numero(c.horasConsumidas)),
							UI.tarjeta('Horas en exceso', UI.numero(c.horasExceso)),
							UI.tarjeta('Total salas', UI.dinero(c.totalSalas)),
							UI.tarjeta('Total servicios', UI.dinero(c.totalServicios)),
							UI.tarjeta('Cargos por cancelación', UI.dinero(c.cargosCancelacion)),
							UI.tarjeta('Reservas', String(c.cantidadReservas))));
				} catch (error) {
					UI.limpiar(zona);
					UI.error(mensaje, error);
				}
			};

			form.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.conEnvio(boton, cargar);
			});
			UI.reemplazar(contenedor, UI.el('section', { class: 'panel' },
				UI.el('h2', { text: 'Mi consumo' }), form, mensaje, zona));
			cargar();
		}
	};

	window.Consumo = Consumo;
}());
