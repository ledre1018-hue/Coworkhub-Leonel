package com.coworkhub.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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

	/** RN-12: el equipamiento esta asignado a alguna sala. */
	boolean existsByEquipmentId(Long equipmentId);

	long countByLocationId(Long locationId);

}
