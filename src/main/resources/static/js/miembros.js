/*
 * Miembros (RF-02), para ADMIN y RECEPTIONIST: listar con filtros ?nombre= y ?estado=, registrar (miembro + cuenta),
 * editar (nombre, email, plan), suspender/activar y eliminar.
 */
(function () {
	'use strict';

	const opcionesEstado = Object.keys(UI.ESTADOS_MIEMBRO).map((k) => ({ valor: k, texto: UI.ESTADOS_MIEMBRO[k] }));

	const Miembros = {
		render(contenedor) {
			const mensaje = UI.cajaMensaje();
			const zonaFormulario = UI.el('div');
			const zonaTabla = UI.el('div');

			const nombre = UI.input('nombre', { type: 'search', placeholder: 'Parte del nombre' });
			const estado = UI.select('estado', opcionesEstado, '', 'Todos');
			const botonBuscar = UI.el('button', { type: 'submit', class: 'boton', text: 'Buscar' });
			const filtros = UI.el('form', { class: 'formulario' },
				UI.campo('Nombre', nombre), UI.campo('Estado', estado),
				UI.el('div', { class: 'acciones-formulario' }, botonBuscar));

			const cargar = async () => {
				UI.cargando(zonaTabla);
				try {
					const miembros = await Api.get('api/miembros', { nombre: nombre.value.trim(), estado: estado.value });
					UI.reemplazar(zonaTabla, UI.tabla([
						{ titulo: 'Documento', valor: (m) => m.documento },
						{ titulo: 'Nombre', valor: (m) => m.nombreCompleto },
						{ titulo: 'Email', valor: (m) => m.email },
						{ titulo: 'Plan', valor: (m) => m.planNombre },
						{ titulo: 'Usuario', valor: (m) => m.username || '—' },
						{ titulo: 'Estado', valor: (m) => UI.insignia(m.estado, UI.ESTADOS_MIEMBRO) },
						{
							titulo: 'Acciones',
							valor: (m) => UI.el('div', { class: 'grupo-botones' },
								UI.boton('Editar', () => abrirFormulario(m), 'boton-secundario boton-pequeno'),
								m.estado === 'ACTIVE'
									? UI.boton('Suspender', (e) => cambiarEstado(m, 'suspender', e.currentTarget), 'boton-secundario boton-pequeno')
									: UI.boton('Activar', (e) => cambiarEstado(m, 'activar', e.currentTarget), 'boton-secundario boton-pequeno'),
								UI.boton('Eliminar', (e) => eliminar(m, e.currentTarget), 'boton-peligro boton-pequeno'))
						}
					], miembros, 'No hay miembros que coincidan con el filtro.'));
				} catch (error) {
					UI.limpiar(zonaTabla);
					UI.error(mensaje, error);
				}
			};

			const abrirFormulario = async (miembro) => {
				UI.limpiarMensaje(mensaje);
				UI.cargando(zonaFormulario, 'Preparando formulario…');
				let planes;
				try {
					planes = await Api.get('api/planes');
				} catch (error) {
					UI.limpiar(zonaFormulario);
					UI.error(mensaje, error);
					return;
				}
				const m = miembro || {};
				const campos = {
					nombreCompleto: UI.input('nombreCompleto', { value: m.nombreCompleto || '', maxLength: 150 }),
					email: UI.input('email', { type: 'email', value: m.email || '', maxLength: 150 }),
					planId: UI.select('planId', planes.map((p) => ({ valor: p.id, texto: p.nombre })), m.planId, 'Selecciona…')
				};
				if (!miembro) {
					campos.documento = UI.input('documento', { maxLength: 20 });
					campos.username = UI.input('username', { maxLength: 50, autocomplete: 'off' });
					campos.password = UI.input('password', { type: 'password', autocomplete: 'new-password' });
				}
				const botonGuardar = UI.el('button', { type: 'submit', class: 'boton', text: miembro ? 'Guardar cambios' : 'Registrar' });
				const form = UI.el('form', { class: 'formulario', attrs: { novalidate: true } },
					miembro ? null : UI.campo('Documento', campos.documento),
					UI.campo('Nombre completo', campos.nombreCompleto),
					UI.campo('Email', campos.email),
					UI.campo('Plan', campos.planId),
					miembro ? null : UI.campo('Usuario', campos.username),
					miembro ? null : UI.campo('Contraseña', campos.password),
					UI.el('div', { class: 'acciones-formulario' }, botonGuardar,
						UI.boton('Cancelar', () => UI.limpiar(zonaFormulario), 'boton-secundario')));
				form.addEventListener('submit', (evento) => {
					evento.preventDefault();
					const datos = {
						nombreCompleto: campos.nombreCompleto.value.trim(),
						email: campos.email.value.trim(),
						planId: campos.planId.value ? Number(campos.planId.value) : null
					};
					if (!miembro) {
						datos.documento = campos.documento.value.trim();
						datos.username = campos.username.value.trim();
						datos.password = campos.password.value;
					}
					UI.conEnvio(botonGuardar, async () => {
						try {
							if (miembro) {
								await Api.put('api/miembros/' + miembro.id, datos);
							} else {
								await Api.post('api/miembros', datos);
							}
							UI.limpiar(zonaFormulario);
							UI.exito(mensaje, miembro ? 'Miembro actualizado.' : 'Miembro registrado con su cuenta (rol MEMBER).');
							await cargar();
						} catch (error) {
							UI.error(mensaje, error);
						}
					});
				});
				UI.reemplazar(zonaFormulario, UI.el('div', { class: 'panel' },
					UI.el('h3', { text: miembro ? 'Editar miembro: ' + miembro.nombreCompleto : 'Registrar miembro' }), form));
			};

			const cambiarEstado = (miembro, accion, boton) => UI.conEnvio(boton, async () => {
				try {
					await Api.patch('api/miembros/' + miembro.id + '/' + accion);
					UI.exito(mensaje, accion === 'suspender' ? 'Miembro suspendido.' : 'Miembro activado.');
					await cargar();
				} catch (error) {
					UI.error(mensaje, error);
				}
			});

			const eliminar = async (miembro, boton) => {
				const ok = await UI.confirmar('¿Eliminar a "' + miembro.nombreCompleto + '" y su cuenta? Esta acción no se puede deshacer.', 'Eliminar');
				if (!ok) {
					return;
				}
				await UI.conEnvio(boton, async () => {
					try {
						await Api.del('api/miembros/' + miembro.id);
						UI.exito(mensaje, 'Miembro eliminado.');
						await cargar();
					} catch (error) {
						UI.error(mensaje, error);
					}
				});
			};

			filtros.addEventListener('submit', (evento) => {
				evento.preventDefault();
				UI.conEnvio(botonBuscar, cargar);
			});

			UI.reemplazar(contenedor, UI.el('section', { class: 'panel' },
				UI.el('div', { class: 'encabezado-panel' }, UI.el('h2', { text: 'Miembros' }),
					UI.boton('Registrar miembro', () => abrirFormulario(null))),
				filtros, mensaje, zonaFormulario, zonaTabla));
			cargar();
		}
	};

	window.Miembros = Miembros;
}());
