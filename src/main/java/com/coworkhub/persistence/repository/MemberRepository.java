package com.coworkhub.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByDocumentNumber(String documentNumber);

	boolean existsByEmail(String email);

	List<Member> findByFullNameContainingIgnoreCase(String fullName);

	List<Member> findByStatus(MemberStatus status);

	List<Member> findByFullNameContainingIgnoreCaseAndStatus(String fullName, MemberStatus status);

	long countByPlanId(Long planId);

}
