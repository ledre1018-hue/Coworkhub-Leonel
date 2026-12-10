package com.coworkhub.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.BookingItem;

public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {

	/** RN-12: el servicio adicional se uso en alguna reserva. */
	boolean existsByAdditionalServiceId(Long additionalServiceId);

}
