/* Aplicacion: barra superior, menu segun el rol (RN-13) y cambio de seccion sin recargar (por #hash). */
(function () {
	'use strict';

	const perfil = Sesion.perfil();
	if (!Sesion.token() || !perfil) {
		Sesion.cerrar();
		location.replace('index.html');
		return;
	}

	/** Secciones visibles por rol. */
	const SECCIONES = {
		ADMIN: [
			{ id: 'catalogos', titulo: 'Catálogos', modulo: Catalogos },
			{ id: 'miembros', titulo: 'Miembros', modulo: Miembros },
			{ id: 'reservas', titulo: 'Reservas', modulo: Reservas },
			{ id: 'disponibilidad', titulo: 'Disponibilidad', modulo: Disponibilidad }
		],
		RECEPTIONIST: [
			{ id: 'miembros', titulo: 'Miembros', modulo: Miembros },
			{ id: 'reservas', titulo: 'Reservas', modulo: Reservas },
			{ id: 'disponibilidad', titulo: 'Disponibilidad', modulo: Disponibilidad },
			{ id: 'catalogos', titulo: 'Catálogos', modulo: Catalogos }
		],
		MEMBER: [
			{ id: 'disponibilidad', titulo: 'Disponibilidad', modulo: Disponibilidad },
			{ id: 'reservas', titulo: 'Mis reservas', modulo: Reservas },
			{ id: 'consumo', titulo: 'Mi consumo', modulo: Consumo },
			{ id: 'catalogos', titulo: 'Catálogos', modulo: Catalogos }
		]
	};

	const secciones = SECCIONES[perfil.rol] || [];
	const menu = document.getElementById('menu');
	const contenido = document.getElementById('contenido');
	const app = { perfil };

	document.getElementById('nombre-usuario').textContent = perfil.usuario;
	document.getElementById('rol-usuario').textContent = UI.ROLES[perfil.rol] || perfil.rol;
	document.getElementById('cerrar-sesion').addEventListener('click', () => Auth.salir());

	const enlaces = secciones.map((s) => UI.el('a', { href: '#' + s.id, text: s.titulo, dataset: { id: s.id } }));
	UI.agregar(menu, enlaces);

	function mostrar() {
		const id = location.hash.substring(1);
		const seccion = secciones.find((s) => s.id === id) || secciones[0];
		if (!seccion) {
			UI.reemplazar(contenido, UI.el('p', { text: 'Tu rol no tiene secciones disponibles.' }));
			return;
		}
		enlaces.forEach((a) => a.classList.toggle('activo', a.dataset.id === seccion.id));
		document.title = 'CoWorkHub · ' + seccion.titulo;
		seccion.modulo.render(contenido, app);
		window.scrollTo(0, 0);
	}

	window.addEventListener('hashchange', mostrar);
	mostrar();
}());
