package com.coworkhub.persistence.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Entidad intermedia Booking - AdditionalService, con cantidad y precio aplicado. */
@Entity
@Table(name = "booking_items")
public class BookingItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Integer quantity;

	/** Precio unitario vigente al momento de reservar. */
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal appliedUnitPrice;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "booking_id", nullable = false)
	private Booking booking;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "additional_service_id", nullable = false)
	private AdditionalService additionalService;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getAppliedUnitPrice() {
		return appliedUnitPrice;
	}

	public void setAppliedUnitPrice(BigDecimal appliedUnitPrice) {
		this.appliedUnitPrice = appliedUnitPrice;
	}

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public AdditionalService getAdditionalService() {
		return additionalService;
	}

	public void setAdditionalService(AdditionalService additionalService) {
		this.additionalService = additionalService;
	}

}
