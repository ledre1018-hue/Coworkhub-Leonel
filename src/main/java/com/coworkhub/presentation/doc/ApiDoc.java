package com.coworkhub.presentation.doc;

/**
 * Textos y ejemplos compartidos por la documentacion OpenAPI de los controladores. Los roles son los de la tabla de
 * permisos del proyecto; se aplicaran en la fase de seguridad.
 */
public final class ApiDoc {

	public static final String JSON = "application/json";

	// ---- Roles (tabla de permisos) ----

	public static final String ROL_TODOS = "\n\n**Roles:** ADMIN, RECEPTIONIST, MEMBER.";
	public static final String ROL_ADMIN = "\n\n**Roles:** ADMIN.";
	public static final String ROL_ADMIN_RECEPCION = "\n\n**Roles:** ADMIN, RECEPTIONIST.";
	public static final String ROL_MIEMBRO_PROPIO = "\n\n**Roles:** ADMIN, RECEPTIONIST, MEMBER (un MEMBER solo su propio miembro).";
	public static final String ROL_TODOS_RESERVA_PROPIA = "\n\n**Roles:** ADMIN, RECEPTIONIST, MEMBER (un MEMBER solo sobre sus propias reservas).";
	public static final String ROL_TODOS_CONSUMO_PROPIO = "\n\n**Roles:** ADMIN, RECEPTIONIST, MEMBER (un MEMBER solo su propio consumo).";

	// ---- Descripciones de respuesta ----

	public static final String D400 = "Datos faltantes o con formato inválido (cuerpo, JSON mal formado o parámetros)";
	public static final String D401 = "Falta el token JWT, expiró, está mal firmado o fue alterado";
	public static final String D403 = "El rol del usuario no permite esta operación o el recurso no es suyo (RN-13)";
	public static final String D404 = "Recurso inexistente";
	public static final String D409 = "Se viola una regla de negocio";

	// ---- Ejemplos de ErrorResponse ----

	private static final String TS = "\"timestamp\":\"2030-06-03T13:00:00Z\"}";

	public static final String E400 = "{\"error\":\"El nombre es obligatorio\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E400_PARAMETRO = "{\"error\":\"El parámetro 'id' tiene un valor inválido: 'abc'\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E400_FILTROS = "{\"error\":\"Usa exactamente un filtro: ?miembroId=, ?salaId= junto con ?fecha=, o ?estado=\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E400_MES = "{\"error\":\"El parámetro 'mes' tiene un valor inválido: '2030-13'\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E400_RESERVA = "{\"error\":\"El inicio es obligatorio (formato yyyy-MM-ddTHH:mm)\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E400_LOGIN = "{\"error\":\"El usuario es obligatorio\",\"codigo\":\"VALIDACION\"," + TS;
	public static final String E401_LOGIN = "{\"error\":\"Usuario o contraseña incorrectos\",\"codigo\":\"NO_AUTENTICADO\"," + TS;
	public static final String E401 = "{\"error\":\"Se requiere autenticación: envía el token en el encabezado Authorization: Bearer <token>\",\"codigo\":\"NO_AUTENTICADO\"," + TS;
	public static final String E403 = "{\"error\":\"No tienes permiso para realizar esta operación\",\"codigo\":\"ACCESO_DENEGADO\"," + TS;
	public static final String E404 = "{\"error\":\"La sala con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_SEDE = "{\"error\":\"La sede con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_MIEMBRO = "{\"error\":\"El miembro con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_RESERVA = "{\"error\":\"La reserva con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_PLAN = "{\"error\":\"El plan con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_EQUIPAMIENTO = "{\"error\":\"El equipamiento con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;
	public static final String E404_SERVICIO = "{\"error\":\"El servicio adicional con id 99 no existe\",\"codigo\":\"NO_ENCONTRADO\"," + TS;

	public static final String E409_RN01 = "{\"error\":\"La sala ya está reservada en ese horario\",\"codigo\":\"RN-01\"," + TS;
	public static final String E409_RN02 = "{\"error\":\"La duración debe estar entre 30 minutos y 8 horas, en múltiplos de 30 minutos (se pidieron 45 minutos)\",\"codigo\":\"RN-02\"," + TS;
	public static final String E409_RN03 = "{\"error\":\"La sede 'CoWorkHub Centro' atiende de 07:00 a 21:00\",\"codigo\":\"RN-03\"," + TS;
	public static final String E409_RN04 = "{\"error\":\"La sala 'Sala Andes' admite máximo 10 asistentes (se pidieron 12)\",\"codigo\":\"RN-04\"," + TS;
	public static final String E409_RN05 = "{\"error\":\"El miembro 'Elena Vargas' no está activo y no puede reservar\",\"codigo\":\"RN-05\"," + TS;
	public static final String E409_RN06 = "{\"error\":\"El miembro ya tiene 2 reserva(s) activa(s) futura(s) y su plan permite máximo 2\",\"codigo\":\"RN-06\"," + TS;
	public static final String E409_RN08 = "{\"error\":\"No se puede cancelar: faltan menos de 2 horas para el inicio o la reserva ya empezó\",\"codigo\":\"RN-08\"," + TS;
	public static final String E409_RN09 = "{\"error\":\"No se puede confirmar una reserva en estado CANCELLED\",\"codigo\":\"RN-09\"," + TS;
	public static final String E409_RN10 = "{\"error\":\"Solo se pueden agregar servicios mientras la reserva está PENDING (está CONFIRMED)\",\"codigo\":\"RN-10\"," + TS;
	public static final String E409_RN11 = "{\"error\":\"Ya existe un plan con el nombre 'Básico'\",\"codigo\":\"RN-11\"," + TS;
	public static final String E409_RN11_SALA = "{\"error\":\"Ya existe una sala con el nombre 'Sala Andes' en la sede 'CoWorkHub Centro'\",\"codigo\":\"RN-11\"," + TS;
	public static final String E409_RN11_EQUIPAMIENTO = "{\"error\":\"Ya existe un equipamiento con el nombre 'Proyector'\",\"codigo\":\"RN-11\"," + TS;
	public static final String E409_RN11_SERVICIO = "{\"error\":\"Ya existe un servicio adicional con el nombre 'Café'\",\"codigo\":\"RN-11\"," + TS;
	public static final String E409_RN11_MIEMBRO = "{\"error\":\"Ya existe un miembro con el email 'ana.gomez@example.com'\",\"codigo\":\"RN-11\"," + TS;
	public static final String E409_RN12_SALA = "{\"error\":\"No se puede eliminar la sala 'Sala Andes' porque tiene 6 reserva(s)\",\"codigo\":\"RN-12\"," + TS;
	public static final String E409_RN12_EQUIPAMIENTO = "{\"error\":\"No se puede eliminar el equipamiento 'Proyector' porque está asignado a una o más salas\",\"codigo\":\"RN-12\"," + TS;
	public static final String E409_RN12_SERVICIO = "{\"error\":\"No se puede eliminar el servicio 'Café' porque se usó en una o más reservas\",\"codigo\":\"RN-12\"," + TS;
	public static final String E409_RN12_PLAN = "{\"error\":\"No se puede eliminar el plan 'Básico' porque tiene 2 miembro(s)\",\"codigo\":\"RN-12\"," + TS;
	public static final String E409_RN12_MIEMBRO = "{\"error\":\"No se puede eliminar el miembro 'Ana Gómez' porque tiene 4 reserva(s)\",\"codigo\":\"RN-12\"," + TS;
	public static final String E409_RN12 = "{\"error\":\"No se puede eliminar la sede 'CoWorkHub Centro' porque tiene 3 sala(s)\",\"codigo\":\"RN-12\"," + TS;

	private ApiDoc() {
	}

}
