package com.coworkhub.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.AdditionalService;

public interface AdditionalServiceRepository extends JpaRepository<AdditionalService, Long> {

	boolean existsByName(String name);

	boolean existsByNameAndIdNot(String name, Long id);

}
