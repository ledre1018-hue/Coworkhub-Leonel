package com.coworkhub.persistence.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {

}
