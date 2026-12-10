package com.coworkhub.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	// Listados: room y member se cargan en la misma consulta para evitar el N+1.

	@Override
	@EntityGraph(attributePaths = { "room", "member" })
	List<Booking> findAll();

	@EntityGraph(attributePaths = { "room", "member" })
	List<Booking> findByMemberId(Long memberId);

	@EntityGraph(attributePaths = { "room", "member" })
	List<Booking> findByStatus(BookingStatus status);

	@EntityGraph(attributePaths = { "room", "member" })
	List<Booking> findByRoomIdAndStartTimeBetween(Long roomId, LocalDateTime from, LocalDateTime to);

	long countByRoomId(Long roomId);

	long countByMemberId(Long memberId);

	/**
	 * RN-01: reservas PENDING o CONFIRMED de la sala que se cruzan con el rango [start, end).
	 * Dos rangos se cruzan si b.start &lt; end y b.end &gt; start; una que termina justo cuando empieza la otra no se cruza.
	 */
	@Query("""
			select count(b) from Booking b
			where b.room.id = :roomId
			  and b.status in (com.coworkhub.persistence.entity.BookingStatus.PENDING,
			                   com.coworkhub.persistence.entity.BookingStatus.CONFIRMED)
			  and b.startTime < :end
			  and b.endTime > :start
			""")
	long countOverlapping(@Param("roomId") Long roomId, @Param("start") LocalDateTime start,
			@Param("end") LocalDateTime end);

	/**
	 * RN-06: reservas activas (PENDING o CONFIRMED) del miembro que aun no han empezado.
	 */
	@Query("""
			select count(b) from Booking b
			where b.member.id = :memberId
			  and b.status in (com.coworkhub.persistence.entity.BookingStatus.PENDING,
			                   com.coworkhub.persistence.entity.BookingStatus.CONFIRMED)
			  and b.startTime > :now
			""")
	long countActiveFutureByMember(@Param("memberId") Long memberId, @Param("now") LocalDateTime now);

}
