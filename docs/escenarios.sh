#!/usr/bin/env bash
#
# CoWorkHub - ejecuta los 14 escenarios de aceptacion contra la API en marcha.
#
# Uso:    SERVER_PORT=8082 docs/escenarios.sh            (por defecto usa el puerto 8082)
# Salida: una linea PASS/FAIL por escenario con el codigo HTTP y el "codigo" de error obtenidos, y un resumen.
#         Codigo de salida 0 si los 14 pasan; 1 si alguno falla; 2 si la API no responde o falla el login.
#
# Requisitos: bash, curl y GNU date (Linux). No necesita python3 ni jq: el JSON se lee con grep/sed.
# Las fechas se calculan relativas a la hora actual (misma zona horaria que el servidor) y dentro del horario de
# la sede. Se puede correr varias veces: lo que crea se cancela al final (ver "limpiar"), y las salas se eligen
# con GET /api/disponibilidad para no chocar con reservas de ejecuciones anteriores.

set -u
export LC_ALL=C   # punto decimal en awk/printf, sin importar el idioma del sistema

BASE="http://localhost:${SERVER_PORT:-8082}"
TMP="$(mktemp -d)"
CREADAS=()        # reservas creadas por el script, se cancelan al final
PASADOS=0
FALLIDOS=0

# Sedes de import.sql: 1 = Centro (07:00-21:00), 2 = Norte (08:00-20:00)
SEDE_CENTRO=1
CENTRO_ABRE="07:00"
CENTRO_CIERRA="21:00"
# Miembros de import.sql: 1 Ana (Profesional), 2 Luis (Basico), 3 Carla (Empresarial, max 10), 4 Diego (Basico, 0 h)
CARLA=3
DIEGO=4

# ------------------------------------------------------------------ utilidades

# peticion METODO RUTA TOKEN [CUERPO] -> deja el codigo en $HTTP y el cuerpo en $CUERPO
peticion() {
	local metodo=$1 ruta=$2 token=$3 cuerpo=${4:-}
	local args=(-s -o "$TMP/r" -w '%{http_code}' -X "$metodo" -H 'Accept: application/json')
	[ -n "$token" ] && args+=(-H "Authorization: Bearer $token")
	[ -n "$cuerpo" ] && args+=(-H 'Content-Type: application/json' --data "$cuerpo")
	HTTP=$(curl "${args[@]}" "$BASE$ruta")
	CUERPO=$(cat "$TMP/r" 2>/dev/null)
}

# campo NOMBRE JSON -> primer valor del campo (texto o numero) en el JSON
campo() {
	grep -oE "\"$1\":\"?[^\",}]*" <<<"$2" | head -1 | sed -E "s/^\"$1\":\"?//"
}

# cuenta OCURRENCIAS de "campo":"valor" en el JSON
contar() {
	grep -oE "\"$1\":\"$2\"" <<<"$3" | wc -l | tr -d ' '
}

# resultado N DESCRIPCION OK(0/1) DETALLE
resultado() {
	local n=$1 descripcion=$2 ok=$3 detalle=$4
	if [ "$ok" = 1 ]; then
		PASADOS=$((PASADOS + 1))
		printf 'PASS  Escenario %-2s - %-58s %s\n' "$n" "$descripcion" "$detalle"
	else
		FALLIDOS=$((FALLIDOS + 1))
		printf 'FAIL  Escenario %-2s - %-58s %s\n' "$n" "$descripcion" "$detalle"
	fi
}

# obtenido -> "HTTP 409, codigo RN-01" (codigo "-" si la respuesta no es un error)
obtenido() {
	local c
	c=$(campo codigo "$CUERPO")
	echo "HTTP $HTTP, codigo ${c:--}"
}

# espera HTTP CODIGO -> 1 si la ultima respuesta coincide
espera() {
	if [ "$HTTP" = "$1" ] && [ "$(campo codigo "$CUERPO")" = "$2" ]; then echo 1; else echo 0; fi
}

# igual A B -> 1 si los decimales A y B son iguales
igual() {
	awk -v a="$1" -v b="$2" 'BEGIN { d = a - b; if (d < 0) d = -d; print (a != "" && b != "" && d < 0.005) ? 1 : 0 }'
}

# fecha_hora EPOCH -> 2030-06-04T10:00:00
fecha_hora() {
	date -d "@$1" +%Y-%m-%dT%H:%M:00
}

# buscar_horario DESDE_MIN HASTA_MIN ABRE CIERRA DURACION_MIN -> epoch del primer inicio en bloques de 30 min,
# entre ahora+DESDE y ahora+HASTA, con inicio y fin el mismo dia y dentro del horario de la sede
buscar_horario() {
	local desde=$1 hasta=$2 abre=$3 cierra=$4 duracion=$(($5 * 60))
	local ahora t limite hi hf
	ahora=$(date +%s)
	t=$(((ahora + desde * 60 + 1799) / 1800 * 1800))
	limite=$((ahora + hasta * 60))
	while [ "$t" -le "$limite" ]; do
		hi=$(date -d "@$t" +%H:%M)
		hf=$(date -d "@$((t + duracion))" +%H:%M)
		if [ "$(date -d "@$t" +%F)" = "$(date -d "@$((t + duracion))" +%F)" ] \
			&& [[ ! "$hi" < "$abre" ]] && [[ ! "$hf" > "$cierra" ]]; then
			echo "$t"
			return 0
		fi
		t=$((t + 1800))
	done
	return 1
}

# sala_libre SEDE INICIO FIN TOKEN -> id de la primera sala libre (GET /api/disponibilidad)
sala_libre() {
	local fecha=${2%%T*} hi=${2#*T} hf=${3#*T}
	peticion GET "/api/disponibilidad?sedeId=$1&fecha=$fecha&horaInicio=${hi:0:5}&horaFin=${hf:0:5}" "$4"
	[ "$HTTP" = 200 ] && campo id "$CUERPO"
}

# reservar TOKEN SALA MIEMBRO INICIO FIN ASISTENTES [SERVICIOS_JSON] -> respuesta en $HTTP/$CUERPO
reservar() {
	local servicios=${7:-[]}
	peticion POST /api/reservas "$1" \
		"{\"salaId\":$2,\"miembroId\":$3,\"inicio\":\"$4\",\"fin\":\"$5\",\"asistentes\":$6,\"servicios\":$servicios}"
	if [ "$HTTP" = 201 ]; then
		CREADAS+=("$(campo id "$CUERPO")")
	fi
}

login() {
	peticion POST /auth/login "" "{\"username\":\"$1\",\"password\":\"$2\"}"
	if [ "$HTTP" != 200 ]; then
		echo "No se pudo iniciar sesion como $1 (HTTP $HTTP): $CUERPO" >&2
		exit 2
	fi
	campo token "$CUERPO"
}

# Cancela lo que el script creo (las ya canceladas responden 409 RN-09 y se ignoran)
limpiar() {
	local id
	for id in "${CREADAS[@]}"; do
		[ -n "$id" ] && curl -s -o /dev/null -X POST -H "Authorization: Bearer $TOKEN_ADMIN" "$BASE/api/reservas/$id/cancelar"
	done
	rm -rf "$TMP"
}

# ------------------------------------------------------------------ inicio

if [ "$(curl -s -o /dev/null -w '%{http_code}' "$BASE/actuator/health")" != 200 ]; then
	echo "La API no responde en $BASE (arranca la app con SERVER_PORT=${SERVER_PORT:-8082} ./mvnw spring-boot:run)" >&2
	exit 2
fi

echo "CoWorkHub - escenarios de aceptacion"
echo "API: $BASE    Fecha y hora local: $(date '+%Y-%m-%d %H:%M:%S %Z')"
echo

TOKEN_ADMIN=$(login leonel leo1018)
TOKEN_RECEPCION=$(login recepcion recep123)
TOKEN_ANA=$(login ana ana123)
TOKEN_LUIS=$(login luis luis123)
[ -n "$TOKEN_ADMIN" ] && [ -n "$TOKEN_RECEPCION" ] && [ -n "$TOKEN_ANA" ] && [ -n "$TOKEN_LUIS" ] || exit 2
trap limpiar EXIT
echo "Login correcto: leonel (ADMIN), recepcion (RECEPTIONIST), ana y luis (MEMBER)"
echo

DIA8=$(date -d '+8 days' +%F)

# ------------------------------------------------------------------ 1: reserva con 2 servicios

INICIO="${DIA8}T15:00:00"
FIN="${DIA8}T17:00:00"
SALA=$(sala_libre $SEDE_CENTRO "$INICIO" "$FIN" "$TOKEN_RECEPCION")
reservar "$TOKEN_RECEPCION" "${SALA:-0}" $DIEGO "$INICIO" "$FIN" 1 \
	'[{"servicioId":1,"cantidad":2},{"servicioId":2,"cantidad":1}]'
SALA_COSTO=$(campo costoSala "$CUERPO")
SERVICIOS_COSTO=$(campo costoServicios "$CUERPO")
TOTAL=$(campo costoTotal "$CUERPO")
SUMA=$(awk -v a="$SALA_COSTO" -v b="$SERVICIOS_COSTO" 'BEGIN { print a + b }')
OK=0
if [ "$HTTP" = 201 ] && [ "$(igual "$SERVICIOS_COSTO" 10500)" = 1 ] && [ "$(igual "$TOTAL" "$SUMA")" = 1 ] \
	&& awk -v s="$SALA_COSTO" 'BEGIN { exit !(s > 0) }'; then OK=1; fi
resultado 1 "Reservar sala con 2 servicios" $OK \
	"$(obtenido); sala $SALA_COSTO + servicios $SERVICIOS_COSTO = total $TOTAL (esperado 201)"
# Se cancela de una vez (faltan 8 dias: sin cargo) para que Diego (plan Basico, maximo 2 activas) pueda reservar
# en los escenarios 5 y 6
ID1=$(campo id "$CUERPO")
[ "$HTTP" = 201 ] && peticion POST "/api/reservas/$ID1/cancelar" "$TOKEN_ADMIN"

# ------------------------------------------------------------------ 2 y 3: traslape y reserva contigua

# Base: la reserva 4 de import.sql (manana 09:00-10:00, Sala Pacifico) si sigue activa y en el futuro;
# si no (la app lleva mas de un dia arriba), el script crea su propia base dentro de 9 dias.
peticion GET /api/reservas/4 "$TOKEN_ADMIN"
BASE_SALA=$(campo salaId "$CUERPO")
BASE_INICIO=$(campo inicio "$CUERPO")
BASE_FIN=$(campo fin "$CUERPO")
BASE_ESTADO=$(campo estado "$CUERPO")
if [ "$HTTP" != 200 ] || [[ "$BASE_ESTADO" != PENDING && "$BASE_ESTADO" != CONFIRMED ]] \
	|| [[ "$BASE_INICIO" < "$(date -d '+2 hours' +%Y-%m-%dT%H:%M:%S)" ]]; then
	DIA9=$(date -d '+9 days' +%F)
	BASE_SALA=4
	BASE_INICIO="${DIA9}T09:00:00"
	BASE_FIN="${DIA9}T10:00:00"
	reservar "$TOKEN_ADMIN" $BASE_SALA $CARLA "$BASE_INICIO" "$BASE_FIN" 2
	BASE_ORIGEN="reserva base creada por el script"
else
	BASE_ORIGEN="reserva 4 de import.sql"
fi
DIA_BASE=${BASE_INICIO%%T*}
BASE_INICIO_EPOCH=$(date -d "${BASE_INICIO/T/ }" +%s)
BASE_FIN_EPOCH=$(date -d "${BASE_FIN/T/ }" +%s)

reservar "$TOKEN_ADMIN" "$BASE_SALA" $CARLA "$(fecha_hora $((BASE_INICIO_EPOCH + 1800)))" \
	"$(fecha_hora $((BASE_FIN_EPOCH + 1800)))" 2
resultado 2 "Traslape con otra reserva de la sala" "$(espera 409 RN-01)" \
	"$(obtenido) (esperado 409 RN-01; base: $BASE_ORIGEN ${BASE_INICIO#*T}-${BASE_FIN#*T} del $DIA_BASE)"

reservar "$TOKEN_ADMIN" "$BASE_SALA" $CARLA "$BASE_FIN" "$(fecha_hora $((BASE_FIN_EPOCH + 3600)))" 2
OK=0; [ "$HTTP" = 201 ] && OK=1
resultado 3 "Reserva contigua (empieza cuando termina la otra)" $OK \
	"$(obtenido) (esperado 201; ${BASE_FIN#*T}-$(date -d "@$((BASE_FIN_EPOCH + 3600))" +%H:%M:%S) del $DIA_BASE)"

# ------------------------------------------------------------------ 4: duracion de 45 min y fuera del horario

reservar "$TOKEN_ADMIN" 2 $CARLA "${DIA8}T10:00:00" "${DIA8}T10:45:00" 2
R45="$(obtenido)"
OK45=$(espera 409 RN-02)
reservar "$TOKEN_ADMIN" 2 $CARLA "${DIA8}T06:00:00" "${DIA8}T07:00:00" 2
RHORARIO="$(obtenido)"
OKHORARIO=$(espera 409 RN-03)
OK=0; [ "$OK45" = 1 ] && [ "$OKHORARIO" = 1 ] && OK=1
resultado 4 "Duracion de 45 min / fuera del horario de la sede" $OK \
	"45 min: $R45 (esperado 409 RN-02); 06:00-07:00: $RHORARIO (esperado 409 RN-03)"

# ------------------------------------------------------------------ 5: cancelar con mas de 24 h (30 h)

T5=$(buscar_horario $((30 * 60)) $((60 * 60)) $CENTRO_ABRE $CENTRO_CIERRA 60)
INICIO=$(fecha_hora "$T5")
FIN=$(fecha_hora $((T5 + 3600)))
SALA=$(sala_libre $SEDE_CENTRO "$INICIO" "$FIN" "$TOKEN_ADMIN")
reservar "$TOKEN_ADMIN" "${SALA:-0}" $DIEGO "$INICIO" "$FIN" 1
CREAR5="$HTTP"
ID5=$(campo id "$CUERPO")
[ "$CREAR5" != 201 ] && echo "      (no se pudo crear la reserva del escenario 5: $(obtenido))"
peticion POST "/api/reservas/${ID5:-0}/cancelar" "$TOKEN_ADMIN"
CARGO=$(campo cargoCancelacion "$CUERPO")
OK=0
if [ "$CREAR5" = 201 ] && [ "$HTTP" = 200 ] && [ "$(campo estado "$CUERPO")" = CANCELLED ] \
	&& [ "$(igual "$CARGO" 0)" = 1 ]; then OK=1; fi
resultado 5 "Cancelar con mas de 24 h (inicio en ~30 h)" $OK \
	"$(obtenido); cargoCancelacion $CARGO (esperado 200 con cargo 0; inicio $INICIO)"

# ------------------------------------------------------------------ 6: cancelar con 5 h (entre 2 y 24 h)

T6=$(buscar_horario $((5 * 60)) $((23 * 60)) $CENTRO_ABRE $CENTRO_CIERRA 60)
INICIO=$(fecha_hora "$T6")
FIN=$(fecha_hora $((T6 + 3600)))
SALA=$(sala_libre $SEDE_CENTRO "$INICIO" "$FIN" "$TOKEN_ADMIN")
reservar "$TOKEN_ADMIN" "${SALA:-0}" $DIEGO "$INICIO" "$FIN" 1
CREAR6="$HTTP"
ID6=$(campo id "$CUERPO")
[ "$CREAR6" != 201 ] && echo "      (no se pudo crear la reserva del escenario 6: $(obtenido))"
peticion POST "/api/reservas/${ID6:-0}/cancelar" "$TOKEN_ADMIN"
SALA_COSTO=$(campo costoSala "$CUERPO")
CARGO=$(campo cargoCancelacion "$CUERPO")
MITAD=$(awk -v s="$SALA_COSTO" 'BEGIN { printf "%.2f", s / 2 }')
OK=0
if [ "$CREAR6" = 201 ] && [ "$HTTP" = 200 ] && [ "$(igual "$CARGO" "$MITAD")" = 1 ] \
	&& awk -v c="$CARGO" 'BEGIN { exit !(c > 0) }'; then OK=1; fi
HORAS6=$(((T6 - $(date +%s)) / 3600))
resultado 6 "Cancelar con 5 h (menos de 24 h): cargo del 50 %" $OK \
	"$(obtenido); costoSala $SALA_COSTO, cargoCancelacion $CARGO (esperado 200 con $MITAD; faltaban ~${HORAS6} h)"

# ------------------------------------------------------------------ 7: cancelar con 1 h (menos de 2 h)

# Reserva nueva que empieza entre 62 y 115 minutos (la anticipacion minima es 1 h). Si a esta hora la sede ya
# cerro, se usa la reserva 3 de import.sql (CONFIRMED, empezaba 90 min despues del arranque de la app).
T7=$(buscar_horario 62 115 $CENTRO_ABRE $CENTRO_CIERRA 30)
ID7=""
ORIGEN7=""
if [ -n "$T7" ]; then
	INICIO=$(fecha_hora "$T7")
	FIN=$(fecha_hora $((T7 + 1800)))
	SALA=$(sala_libre $SEDE_CENTRO "$INICIO" "$FIN" "$TOKEN_ADMIN")
	if [ -n "$SALA" ]; then
		reservar "$TOKEN_ADMIN" "$SALA" $CARLA "$INICIO" "$FIN" 1
		[ "$HTTP" = 201 ] && ID7=$(campo id "$CUERPO") && ORIGEN7="reserva nueva que empieza a las ${INICIO#*T}"
	fi
fi
if [ -z "$ID7" ]; then
	ID7=3
	ORIGEN7="reserva 3 de import.sql (la sede esta cerrada en la proxima hora)"
fi
peticion POST "/api/reservas/$ID7/cancelar" "$TOKEN_ADMIN"
resultado 7 "Cancelar con menos de 2 h" "$(espera 409 RN-08)" "$(obtenido) (esperado 409 RN-08; $ORIGEN7)"

# ------------------------------------------------------------------ 8: confirmar una reserva CANCELLED

peticion POST /api/reservas/14/confirmar "$TOKEN_RECEPCION"
resultado 8 "Confirmar una reserva CANCELLED (reserva 14)" "$(espera 409 RN-09)" "$(obtenido) (esperado 409 RN-09)"

# ------------------------------------------------------------------ 9: un miembro ve la reserva de otro

peticion GET /api/reservas/2 "$TOKEN_ANA"
resultado 9 "Ana (MEMBER) pide la reserva 2 de Luis" "$(espera 403 ACCESO_DENEGADO)" \
	"$(obtenido) (esperado 403 ACCESO_DENEGADO)"

# ------------------------------------------------------------------ 10: sin token y con token alterado

peticion GET /api/reservas/1 ""
SIN_TOKEN="$(obtenido)"
OK_SIN=$(espera 401 NO_AUTENTICADO)
FIRMA=${TOKEN_LUIS##*.}
[ "${FIRMA:0:1}" = A ] && OTRA=B || OTRA=A
peticion GET /api/reservas/7 "${TOKEN_LUIS%.*}.${OTRA}${FIRMA:1}"
ALTERADO="$(obtenido)"
OK_ALT=$(espera 401 NO_AUTENTICADO)
OK=0; [ "$OK_SIN" = 1 ] && [ "$OK_ALT" = 1 ] && OK=1
resultado 10 "Sin token / con token alterado" $OK \
	"sin token: $SIN_TOKEN; alterado: $ALTERADO (esperado 401 NO_AUTENTICADO)"

# ------------------------------------------------------------------ 11: eliminar sala con reservas

peticion DELETE /api/salas/1 "$TOKEN_ADMIN"
resultado 11 "Eliminar la Sala Andes (tiene reservas futuras)" "$(espera 409 RN-12)" "$(obtenido) (esperado 409 RN-12)"

# ------------------------------------------------------------------ 12: sede sin nombre

peticion POST /api/sedes "$TOKEN_ADMIN" \
	'{"nombre":"","ciudad":"Cali","direccion":"Calle 1 # 2-3","horaApertura":"08:00","horaCierre":"18:00"}'
resultado 12 "Crear una sede sin nombre" "$(espera 400 VALIDACION)" "$(obtenido) (esperado 400 VALIDACION)"

# ------------------------------------------------------------------ 13: dos solicitudes simultaneas

DIA10=$(date -d '+10 days' +%F)
INICIO="${DIA10}T14:00:00"
FIN="${DIA10}T15:00:00"
SALA=$(sala_libre $SEDE_CENTRO "$INICIO" "$FIN" "$TOKEN_ADMIN")
for i in 1 2; do
	MIEMBRO=$CARLA
	[ $i = 2 ] && MIEMBRO=1
	curl -s -o "$TMP/c$i" -w '%{http_code}' -X POST "$BASE/api/reservas" -H "Authorization: Bearer $TOKEN_ADMIN" \
		-H 'Content-Type: application/json' \
		--data "{\"salaId\":${SALA:-0},\"miembroId\":$MIEMBRO,\"inicio\":\"$INICIO\",\"fin\":\"$FIN\",\"asistentes\":1}" \
		>"$TMP/h$i" &
done
wait
H1=$(cat "$TMP/h1")
H2=$(cat "$TMP/h2")
C1=$(campo codigo "$(cat "$TMP/c1")")
C2=$(campo codigo "$(cat "$TMP/c2")")
for i in 1 2; do
	[ "$(cat "$TMP/h$i")" = 201 ] && CREADAS+=("$(campo id "$(cat "$TMP/c$i")")")
done
OK=0
if { [ "$H1" = 201 ] && [ "$H2" = 409 ] && [ "$C2" = RN-01 ]; } \
	|| { [ "$H1" = 409 ] && [ "$C1" = RN-01 ] && [ "$H2" = 201 ]; }; then OK=1; fi
resultado 13 "Dos solicitudes simultaneas a la misma sala y hora" $OK \
	"A: HTTP $H1, codigo ${C1:--}; B: HTTP $H2, codigo ${C2:--} (esperado un 201 y un 409 RN-01)"

# ------------------------------------------------------------------ 14: miembros suspendidos

peticion GET "/api/miembros?estado=SUSPENDED" "$TOKEN_RECEPCION"
TOTAL_MIEMBROS=$(grep -o '"documento":' <<<"$CUERPO" | wc -l | tr -d ' ')
SUSPENDIDOS=$(contar estado SUSPENDED "$CUERPO")
OK=0
if [ "$HTTP" = 200 ] && [ "$TOTAL_MIEMBROS" -ge 1 ] && [ "$TOTAL_MIEMBROS" = "$SUSPENDIDOS" ]; then OK=1; fi
resultado 14 "Listar miembros ?estado=SUSPENDED" $OK \
	"$(obtenido); $TOTAL_MIEMBROS miembro(s), $SUSPENDIDOS SUSPENDED (esperado 200 solo suspendidos)"

# ------------------------------------------------------------------ resumen

echo
echo "Resumen: $PASADOS/14 PASS, $FALLIDOS FAIL"
[ "$FALLIDOS" = 0 ]
