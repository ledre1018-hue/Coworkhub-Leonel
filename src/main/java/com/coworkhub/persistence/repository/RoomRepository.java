package com.coworkhub.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Room;

public interface RoomRepository extends JpaRepository<Room, Long> {

	List<Room> findByLocationId(Long locationId);

	boolean existsByNameAndLocationId(String name, Long locationId);

	long countByLocationId(Long locationId);

}
