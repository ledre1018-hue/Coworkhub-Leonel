package com.coworkhub.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByDocumentNumber(String documentNumber);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	// Listados: plan y cuenta en la misma consulta para evitar el N+1.

	@Override
	@EntityGraph(attributePaths = { "plan", "userAccount" })
	List<Member> findAll();

	@EntityGraph(attributePaths = { "plan", "userAccount" })
	List<Member> findByFullNameContainingIgnoreCase(String fullName);

	@EntityGraph(attributePaths = { "plan", "userAccount" })
	List<Member> findByStatus(MemberStatus status);

	@EntityGraph(attributePaths = { "plan", "userAccount" })
	List<Member> findByFullNameContainingIgnoreCaseAndStatus(String fullName, MemberStatus status);

	long countByPlanId(Long planId);

}
