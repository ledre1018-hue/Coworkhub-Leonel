package com.coworkhub.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

	boolean existsByName(String name);

	boolean existsByNameAndIdNot(String name, Long id);

}
