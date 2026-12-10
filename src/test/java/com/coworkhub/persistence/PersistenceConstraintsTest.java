package com.coworkhub.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.RoomRepository;

/** Restricciones de unicidad (RN-11) y consulta de cruce de horarios (RN-01). Cada test hace rollback. */
@SpringBootTest
@Transactional
class PersistenceConstraintsTest {

	private final MemberRepository members;
	private final MembershipPlanRepository plans;
	private final RoomRepository rooms;
	private final BookingRepository bookings;
	private final Clock clock;

	@Autowired
	PersistenceConstraintsTest(MemberRepository members, MembershipPlanRepository plans, RoomRepository rooms,
			BookingRepository bookings, Clock clock) {
		this.members = members;
		this.plans = plans;
		this.rooms = rooms;
		this.bookings = bookings;
		this.clock = clock;
	}

	@Test
	void documentNumberRepetidoFalla() {
		Member existente = members.findAll().getFirst();

		Member duplicado = new Member();
		duplicado.setDocumentNumber(existente.getDocumentNumber());
		duplicado.setFullName("Persona Duplicada");
		duplicado.setEmail("duplicado@example.com");
		duplicado.setStatus(MemberStatus.ACTIVE);
		duplicado.setPlan(plans.findAll().getFirst());

		assertThatThrownBy(() -> members.saveAndFlush(duplicado)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void consultaDeCruceCuentaUnoSiSeCruzaYCeroSiSoloSeTocan() {
		// Dia lejano, sin reservas del import.sql
		LocalDate dia = LocalDate.now(clock).plusDays(60);
		LocalDateTime diez = LocalDateTime.of(dia, LocalTime.of(10, 0));
		LocalDateTime once = diez.plusHours(1);

		Booking booking = new Booking();
		booking.setRoom(rooms.findById(4L).orElseThrow());
		booking.setMember(members.findById(4L).orElseThrow());
		booking.setStartTime(diez);
		booking.setEndTime(once);
		booking.setAttendees(2);
		booking.setStatus(BookingStatus.CONFIRMED);
		booking.setRoomCost(new BigDecimal("45000.00"));
		booking.setTotalCost(new BigDecimal("45000.00"));
		bookings.saveAndFlush(booking);
		Long roomId = booking.getRoom().getId();

		// Se cruza: 10:30-11:30 contra 10:00-11:00
		assertThat(bookings.countOverlapping(roomId, diez.plusMinutes(30), once.plusMinutes(30))).isEqualTo(1);
		// Termina justo al empezar la otra: 11:00-12:00 y 09:00-10:00 no se cruzan
		assertThat(bookings.countOverlapping(roomId, once, once.plusHours(1))).isZero();
		assertThat(bookings.countOverlapping(roomId, diez.minusHours(1), diez)).isZero();

		// Una reserva CANCELLED no bloquea el horario
		booking.setStatus(BookingStatus.CANCELLED);
		bookings.saveAndFlush(booking);
		assertThat(bookings.countOverlapping(roomId, diez.plusMinutes(30), once.plusMinutes(30))).isZero();
	}

}
