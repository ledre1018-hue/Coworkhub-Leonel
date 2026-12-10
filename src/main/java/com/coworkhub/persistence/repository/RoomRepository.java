package com.coworkhub.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.coworkhub.persistence.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

	// Listados: sede y equipamiento en la misma consulta para evitar el N+1.

	@Override
	@EntityGraph(attributePaths = { "location", "equipment" })
	List<Room> findAll();

	@EntityGraph(attributePaths = { "location", "equipment" })
	List<Room> findByLocationId(Long locationId);

	boolean existsByNameAndLocationId(String name, Long locationId);

	boolean existsByNameAndLocationIdAndIdNot(String name, Long locationId, Long id);

	/**
	 * RN-01 con concurrencia: SELECT ... FOR UPDATE sobre la fila de la sala. Dos reservas simultaneas a la misma
	 * sala quedan en fila: la segunda espera a que la primera confirme y entonces ve su reserva.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select r from Room r where r.id = :id")
	Optional<Room> findByIdForUpdate(@Param("id") Long id);

	/**
	 * RF-04: salas activas de la sede, con capacidad suficiente y sin reservas PENDING/CONFIRMED que se crucen con
	 * [inicio, fin). Trae sede y equipamiento en la misma consulta (sin N+1).
	 */
	@EntityGraph(attributePaths = { "location", "equipment" })
	@Query("""
			select r from Room r
			where r.location.id = :sedeId
			  and r.active = true
			  and r.capacity >= :capacidadMinima
			  and not exists (
			      select b.id from Booking b
			      where b.room = r
			        and b.status in (com.coworkhub.persistence.entity.BookingStatus.PENDING,
			                         com.coworkhub.persistence.entity.BookingStatus.CONFIRMED)
			        and b.startTime < :fin
			        and b.endTime > :inicio)
			order by r.id
			""")
	List<Room> findDisponibles(@Param("sedeId") Long sedeId, @Param("inicio") LocalDateTime inicio,
			@Param("fin") LocalDateTime fin, @Param("capacidadMinima") int capacidadMinima);

	/** RN-12: el equipamiento esta asignado a alguna sala. */
	boolean existsByEquipmentId(Long equipmentId);

	long countByLocationId(Long locationId);

}
