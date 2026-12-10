package com.coworkhub.persistence.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "membership_plans")
public class MembershipPlan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String name;

	@Column(nullable = false)
	private Integer includedHoursPerMonth;

	/** Descuento sobre horas excedentes, como porcentaje de 0 a 100 (20.00 = 20 %). */
	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal overageDiscount;

	@Column(nullable = false)
	private Integer maxActiveBookings;

	@OneToMany(mappedBy = "plan", fetch = FetchType.LAZY)
	private List<Member> members = new ArrayList<>();

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getIncludedHoursPerMonth() {
		return includedHoursPerMonth;
	}

	public void setIncludedHoursPerMonth(Integer includedHoursPerMonth) {
		this.includedHoursPerMonth = includedHoursPerMonth;
	}

	public BigDecimal getOverageDiscount() {
		return overageDiscount;
	}

	public void setOverageDiscount(BigDecimal overageDiscount) {
		this.overageDiscount = overageDiscount;
	}

	public Integer getMaxActiveBookings() {
		return maxActiveBookings;
	}

	public void setMaxActiveBookings(Integer maxActiveBookings) {
		this.maxActiveBookings = maxActiveBookings;
	}

	public List<Member> getMembers() {
		return members;
	}

	public void setMembers(List<Member> members) {
		this.members = members;
	}

}
