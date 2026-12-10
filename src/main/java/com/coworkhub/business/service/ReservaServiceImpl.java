package com.coworkhub.business.service;

import static com.coworkhub.business.exception.ReglaNegocioException.RN_01_TRASLAPE;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_02_DURACION;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_03_HORARIO;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_04_SALA;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_05_MIEMBRO_ACTIVO;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_06_MAX_RESERVAS;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_08_CANCELACION_TARDIA;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_09_TRANSICION;
import static com.coworkhub.business.exception.ReglaNegocioException.RN_10_SERVICIOS;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.costo.CalculadoraCostoSala;
import com.coworkhub.business.costo.SolicitudCosto;
import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.business.exception.SolicitudInvalidaException;
import com.coworkhub.config.ConfiguracionNegocio;
import com.coworkhub.persistence.entity.AdditionalService;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingItem;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Location;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Room;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.presentation.dto.ReservaRequest;
import com.coworkhub.presentation.dto.ReservaResponse;
import com.coworkhub.presentation.dto.ServicioReservaRequest;

@Service
@Transactional(readOnly = true)
public class ReservaServiceImpl implements ReservaService {

	private static final Duration DURACION_MINIMA = Duration.ofMinutes(30);
	private static final Duration DURACION_MAXIMA = Duration.ofHours(8);
	private static final Duration CANCELACION_SIN_CARGO = Duration.ofHours(24);
	private static final Duration CANCELACION_CON_CARGO = Duration.ofHours(2);
	private static final BigDecimal PORCENTAJE_CARGO = new BigDecimal("0.50");

	private final BookingRepository bookingRepository;
	private final RoomRepository roomRepository;
	private final MemberRepository memberRepository;
	private final AdditionalServiceRepository additionalServiceRepository;
	private final CalculadoraCostoSala calculadoraCosto;
	private final ConfiguracionNegocio configuracion;
	private final Clock clock;

	/** Recibe la CalculadoraCostoSala @Primary (la que aplica el plan). */
	public ReservaServiceImpl(BookingRepository bookingRepository, RoomRepository roomRepository,
			MemberRepository memberRepository, AdditionalServiceRepository additionalServiceRepository,
			CalculadoraCostoSala calculadoraCosto, ConfiguracionNegocio configuracion, Clock clock) {
		this.bookingRepository = bookingRepository;
		this.roomRepository = roomRepository;
		this.memberRepository = memberRepository;
		this.additionalServiceRepository = additionalServiceRepository;
		this.calculadoraCosto = calculadoraCosto;
		this.configuracion = configuracion;
		this.clock = clock;
	}

	// ---------------------------------------------------------------- crear (RF-05)

	/**
	 * READ_COMMITTED + lock pesimista de la sala como PRIMERA consulta: si dos solicitudes llegan a la vez, la segunda
	 * espera el lock y, cuando lo obtiene, la consulta de traslape ya ve la reserva confirmada por la primera.
	 */
	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public ReservaResponse crear(ReservaRequest request) {
		Room room = roomRepository.findByIdForUpdate(request.salaId())
			.orElseThrow(() -> RecursoNoEncontradoException.de("La sala", request.salaId()));
		Member member = memberRepository.findById(request.miembroId())
			.orElseThrow(() -> RecursoNoEncontradoException.de("El miembro", request.miembroId()));
		Map<Long, Integer> cantidades = agruparServicios(request.servicios());
		Map<Long, AdditionalService> servicios = buscarServicios(cantidades.keySet());

		LocalDateTime inicio = request.inicio();
		LocalDateTime fin = request.fin();
		LocalDateTime ahora = LocalDateTime.now(clock);

		validarDuracion(inicio, fin);
		validarHorario(room.getLocation(), inicio, fin, ahora);
		validarSala(room, request.asistentes());
		validarMiembro(member, ahora);
		if (bookingRepository.countOverlapping(room.getId(), inicio, fin) > 0) {
			throw new ReglaNegocioException(RN_01_TRASLAPE, "La sala '" + room.getName()
					+ "' ya tiene una reserva pendiente o confirmada que se cruza con ese horario");
		}

		Booking booking = new Booking();
		booking.setRoom(room);
		booking.setMember(member);
		booking.setStartTime(inicio);
		booking.setEndTime(fin);
		booking.setAttendees(request.asistentes());
		booking.setStatus(BookingStatus.PENDING);
		booking.setRoomCost(calcularCostoSala(booking));
		cantidades.forEach((servicioId, cantidad) -> booking.addItem(nuevoItem(servicios.get(servicioId), cantidad)));
		recalcularTotales(booking);
		return ReservaResponse.desde(bookingRepository.save(booking));
	}

	/** RN-02: entre 30 min y 8 h, multiplo de 30 min, mismo dia. */
	private void validarDuracion(LocalDateTime inicio, LocalDateTime fin) {
		if (!fin.isAfter(inicio)) {
			throw new ReglaNegocioException(RN_02_DURACION, "El fin de la reserva debe ser posterior al inicio");
		}
		if (!inicio.toLocalDate().equals(fin.toLocalDate())) {
			throw new ReglaNegocioException(RN_02_DURACION, "La reserva debe empezar y terminar el mismo día");
		}
		Duration duracion = Duration.between(inicio, fin);
		if (duracion.compareTo(DURACION_MINIMA) < 0 || duracion.compareTo(DURACION_MAXIMA) > 0
				|| duracion.toSeconds() % DURACION_MINIMA.toSeconds() != 0) {
			throw new ReglaNegocioException(RN_02_DURACION, "La duración debe estar entre 30 minutos y 8 horas, en "
					+ "múltiplos de 30 minutos (se pidieron " + duracion.toMinutes() + " minutos)");
		}
	}

	/** RN-03: dentro del horario de la sede, en el futuro y con la anticipacion minima configurada. */
	private void validarHorario(Location location, LocalDateTime inicio, LocalDateTime fin, LocalDateTime ahora) {
		if (inicio.toLocalTime().isBefore(location.getOpeningTime())
				|| fin.toLocalTime().isAfter(location.getClosingTime())) {
			throw new ReglaNegocioException(RN_03_HORARIO, "La sede '" + location.getName() + "' atiende de "
					+ location.getOpeningTime() + " a " + location.getClosingTime());
		}
		int horas = configuracion.getMinAdvanceHours();
		if (inicio.isBefore(ahora.plusHours(horas))) {
			throw new ReglaNegocioException(RN_03_HORARIO,
					"La reserva debe ser en el futuro y con al menos " + horas + " hora(s) de anticipación");
		}
	}

	/** RN-04: sala activa y asistentes dentro de la capacidad. */
	private void validarSala(Room room, int asistentes) {
		if (!room.isActive()) {
			throw new ReglaNegocioException(RN_04_SALA, "La sala '" + room.getName() + "' no está activa");
		}
		if (asistentes > room.getCapacity()) {
			throw new ReglaNegocioException(RN_04_SALA, "La sala '" + room.getName() + "' admite máximo "
					+ room.getCapacity() + " asistentes (se pidieron " + asistentes + ")");
		}
	}

	/** RN-05 (miembro ACTIVE) y RN-06 (reservas activas futuras por debajo del maximo del plan). */
	private void validarMiembro(Member member, LocalDateTime ahora) {
		if (member.getStatus() != MemberStatus.ACTIVE) {
			throw new ReglaNegocioException(RN_05_MIEMBRO_ACTIVO,
					"El miembro '" + member.getFullName() + "' no está activo y no puede reservar");
		}
		int maximo = member.getPlan().getMaxActiveBookings();
		long activas = bookingRepository.countActiveFutureByMember(member.getId(), ahora);
		if (activas >= maximo) {
			throw new ReglaNegocioException(RN_06_MAX_RESERVAS, "El miembro ya tiene " + activas
					+ " reserva(s) activa(s) futura(s) y su plan permite máximo " + maximo);
		}
	}

	/** RN-07: costo de sala segun las horas ya consumidas por el miembro en el mes de la reserva. */
	private BigDecimal calcularCostoSala(Booking booking) {
		MembershipPlan plan = booking.getMember().getPlan();
		YearMonth mes = YearMonth.from(booking.getStartTime());
		List<Booking> delMes = bookingRepository.findByMemberIdAndPeriodo(booking.getMember().getId(),
				mes.atDay(1).atStartOfDay(), mes.plusMonths(1).atDay(1).atStartOfDay());
		SolicitudCosto solicitud = new SolicitudCosto(booking.getRoom().getHourlyRate(), ReglasConsumo.horas(booking),
				ReglasConsumo.horasConsumidas(delMes), plan.getIncludedHoursPerMonth(), plan.getOverageDiscount());
		return calculadoraCosto.calcular(solicitud);
	}

	// ---------------------------------------------------------------- consultas

	@Override
	public ReservaResponse obtener(Long id) {
		return ReservaResponse.desde(bookingRepository.findWithDetailsById(id)
			.orElseThrow(() -> RecursoNoEncontradoException.de("La reserva", id)));
	}

	@Override
	public List<ReservaResponse> listar(Long miembroId, Long salaId, LocalDate fecha, BookingStatus estado) {
		boolean porMiembro = miembroId != null;
		boolean porSala = salaId != null || fecha != null;
		boolean porEstado = estado != null;
		int filtros = (porMiembro ? 1 : 0) + (porSala ? 1 : 0) + (porEstado ? 1 : 0);
		if (filtros != 1 || (porSala && (salaId == null || fecha == null))) {
			throw new SolicitudInvalidaException(
					"Usa exactamente un filtro: ?miembroId=, ?salaId= junto con ?fecha=, o ?estado=");
		}
		List<Booking> bookings;
		if (porMiembro) {
			if (!memberRepository.existsById(miembroId)) {
				throw RecursoNoEncontradoException.de("El miembro", miembroId);
			}
			bookings = bookingRepository.findByMemberId(miembroId);
		}
		else if (porSala) {
			if (!roomRepository.existsById(salaId)) {
				throw RecursoNoEncontradoException.de("La sala", salaId);
			}
			bookings = bookingRepository.findByRoomIdAndStartTimeBetween(salaId, fecha.atStartOfDay(),
					fecha.plusDays(1).atStartOfDay().minusNanos(1));
		}
		else {
			bookings = bookingRepository.findByStatus(estado);
		}
		return bookings.stream()
			.sorted(Comparator.comparing(Booking::getStartTime).thenComparing(Booking::getId))
			.map(ReservaResponse::desde)
			.toList();
	}

	// ---------------------------------------------------------------- servicios (RN-10)

	@Override
	@Transactional
	public ReservaResponse agregarServicio(Long id, ServicioReservaRequest request) {
		Booking booking = buscarPendiente(id, "agregar servicios");
		AdditionalService servicio = additionalServiceRepository.findById(request.servicioId())
			.orElseThrow(() -> RecursoNoEncontradoException.de("El servicio adicional", request.servicioId()));
		booking.getItems()
			.stream()
			.filter(i -> i.getAdditionalService().getId().equals(servicio.getId()))
			.findFirst()
			// Ya estaba: suma la cantidad y conserva el precio aplicado cuando se agrego
			.ifPresentOrElse(i -> i.setQuantity(i.getQuantity() + request.cantidad()),
					() -> booking.addItem(nuevoItem(servicio, request.cantidad())));
		recalcularTotales(booking);
		return ReservaResponse.desde(booking);
	}

	@Override
	@Transactional
	public ReservaResponse quitarServicio(Long id, Long servicioId) {
		Booking booking = buscarPendiente(id, "quitar servicios");
		BookingItem item = booking.getItems()
			.stream()
			.filter(i -> i.getAdditionalService().getId().equals(servicioId))
			.findFirst()
			.orElseThrow(() -> new RecursoNoEncontradoException(
					"La reserva " + id + " no tiene el servicio adicional con id " + servicioId));
		booking.removeItem(item);
		recalcularTotales(booking);
		return ReservaResponse.desde(booking);
	}

	private Booking buscarPendiente(Long id, String accion) {
		Booking booking = buscar(id);
		if (booking.getStatus() != BookingStatus.PENDING) {
			throw new ReglaNegocioException(RN_10_SERVICIOS, "Solo se pueden " + accion
					+ " mientras la reserva está PENDING (está " + booking.getStatus() + ")");
		}
		return booking;
	}

	// ---------------------------------------------------------------- estados (RN-09, RN-08)

	@Override
	@Transactional
	public ReservaResponse confirmar(Long id) {
		Booking booking = buscar(id);
		exigirEstado(booking, "confirmar", BookingStatus.PENDING);
		booking.setStatus(BookingStatus.CONFIRMED);
		return ReservaResponse.desde(booking);
	}

	@Override
	@Transactional
	public ReservaResponse completar(Long id) {
		Booking booking = buscar(id);
		exigirEstado(booking, "completar", BookingStatus.CONFIRMED);
		booking.setStatus(BookingStatus.COMPLETED);
		return ReservaResponse.desde(booking);
	}

	/**
	 * Faltan 24 h o mas: cargo 0 y las horas vuelven al consumo del mes. Faltan menos de 24 h y 2 h o mas: cargo del 50
	 * % del costoSala y la reserva queda marcada lateCancellation, asi sus horas siguen contando como consumidas.
	 * Faltan menos de 2 h o ya empezo: RN-08 y no cambia nada.
	 */
	@Override
	@Transactional
	public ReservaResponse cancelar(Long id) {
		Booking booking = buscar(id);
		exigirEstado(booking, "cancelar", BookingStatus.PENDING, BookingStatus.CONFIRMED);
		Duration faltan = Duration.between(LocalDateTime.now(clock), booking.getStartTime());
		if (faltan.compareTo(CANCELACION_SIN_CARGO) >= 0) {
			booking.setCancellationFee(BigDecimal.ZERO.setScale(2));
			booking.setLateCancellation(false);
		}
		else if (faltan.compareTo(CANCELACION_CON_CARGO) >= 0) {
			booking.setCancellationFee(
					booking.getRoomCost().multiply(PORCENTAJE_CARGO).setScale(2, RoundingMode.HALF_UP));
			booking.setLateCancellation(true);
		}
		else {
			throw new ReglaNegocioException(RN_08_CANCELACION_TARDIA,
					"No se puede cancelar: faltan menos de 2 horas para el inicio o la reserva ya empezó");
		}
		booking.setStatus(BookingStatus.CANCELLED);
		return ReservaResponse.desde(booking);
	}

	private void exigirEstado(Booking booking, String accion, BookingStatus... permitidos) {
		if (!Set.of(permitidos).contains(booking.getStatus())) {
			throw new ReglaNegocioException(RN_09_TRANSICION, "No se puede " + accion + " una reserva en estado "
					+ booking.getStatus());
		}
	}

	// ---------------------------------------------------------------- utilidades

	private Booking buscar(Long id) {
		return bookingRepository.findWithDetailsById(id)
			.orElseThrow(() -> RecursoNoEncontradoException.de("La reserva", id));
	}

	/** Une servicios repetidos en la solicitud sumando sus cantidades. */
	private static Map<Long, Integer> agruparServicios(List<ServicioReservaRequest> servicios) {
		Map<Long, Integer> cantidades = new LinkedHashMap<>();
		if (servicios != null) {
			servicios.forEach(s -> cantidades.merge(s.servicioId(), s.cantidad(), Integer::sum));
		}
		return cantidades;
	}

	private Map<Long, AdditionalService> buscarServicios(Set<Long> ids) {
		if (ids.isEmpty()) {
			return Map.of();
		}
		Map<Long, AdditionalService> encontrados = additionalServiceRepository.findAllById(ids)
			.stream()
			.collect(Collectors.toMap(AdditionalService::getId, Function.identity()));
		if (encontrados.size() != ids.size()) {
			Set<Long> faltantes = new TreeSet<>(ids);
			faltantes.removeAll(encontrados.keySet());
			throw new RecursoNoEncontradoException("No existen los servicios adicionales con id " + faltantes);
		}
		return encontrados;
	}

	/** El item guarda el precio vigente del servicio en este momento. */
	private static BookingItem nuevoItem(AdditionalService servicio, int cantidad) {
		BookingItem item = new BookingItem();
		item.setAdditionalService(servicio);
		item.setQuantity(cantidad);
		item.setAppliedUnitPrice(servicio.getUnitPrice());
		return item;
	}

	private static void recalcularTotales(Booking booking) {
		BigDecimal servicios = booking.getItems()
			.stream()
			.map(i -> i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
			.reduce(BigDecimal.ZERO, BigDecimal::add)
			.setScale(2, RoundingMode.HALF_UP);
		booking.setServicesCost(servicios);
		booking.setTotalCost(booking.getRoomCost().add(servicios).setScale(2, RoundingMode.HALF_UP));
	}

}
