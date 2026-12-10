package com.coworkhub.business.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;
import com.coworkhub.presentation.dto.MiembroRequest;
import com.coworkhub.presentation.dto.MiembroResponse;
import com.coworkhub.presentation.dto.MiembroUpdateRequest;

@Service
@Transactional(readOnly = true)
public class MiembroServiceImpl implements MiembroService {

	private final MemberRepository memberRepository;
	private final MembershipPlanRepository planRepository;
	private final UserAccountRepository userAccountRepository;
	private final BookingRepository bookingRepository;
	private final PasswordEncoder passwordEncoder;

	public MiembroServiceImpl(MemberRepository memberRepository, MembershipPlanRepository planRepository,
			UserAccountRepository userAccountRepository, BookingRepository bookingRepository,
			PasswordEncoder passwordEncoder) {
		this.memberRepository = memberRepository;
		this.planRepository = planRepository;
		this.userAccountRepository = userAccountRepository;
		this.bookingRepository = bookingRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public List<MiembroResponse> listar(String nombre, MemberStatus estado) {
		boolean conNombre = nombre != null && !nombre.isBlank();
		List<Member> members;
		if (conNombre && estado != null) {
			members = memberRepository.findByFullNameContainingIgnoreCaseAndStatus(nombre.trim(), estado);
		}
		else if (conNombre) {
			members = memberRepository.findByFullNameContainingIgnoreCase(nombre.trim());
		}
		else if (estado != null) {
			members = memberRepository.findByStatus(estado);
		}
		else {
			members = memberRepository.findAll();
		}
		return members.stream().map(MiembroResponse::desde).toList();
	}

	@Override
	public MiembroResponse obtener(Long id) {
		return MiembroResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public MiembroResponse registrar(MiembroRequest request) {
		String documento = request.documento().trim();
		String email = request.email().trim();
		String username = request.username().trim();
		if (memberRepository.existsByDocumentNumber(documento)) {
			throw duplicado("Ya existe un miembro con el documento '" + documento + "'");
		}
		if (memberRepository.existsByEmail(email)) {
			throw duplicado("Ya existe un miembro con el email '" + email + "'");
		}
		if (userAccountRepository.existsByUsername(username)) {
			throw duplicado("Ya existe un usuario con el username '" + username + "'");
		}
		MembershipPlan plan = buscarPlan(request.planId());

		UserAccount account = new UserAccount();
		account.setUsername(username);
		account.setPassword(passwordEncoder.encode(request.password()));
		account.setRole(Role.MEMBER);

		Member member = new Member();
		member.setDocumentNumber(documento);
		member.setFullName(request.nombreCompleto().trim());
		member.setEmail(email);
		member.setStatus(MemberStatus.ACTIVE);
		member.setPlan(plan);
		member.setUserAccount(account); // cascade PERSIST guarda la cuenta
		return MiembroResponse.desde(memberRepository.save(member));
	}

	@Override
	@Transactional
	public MiembroResponse actualizar(Long id, MiembroUpdateRequest request) {
		Member member = buscar(id);
		String email = request.email().trim();
		if (memberRepository.existsByEmailAndIdNot(email, id)) {
			throw duplicado("Ya existe un miembro con el email '" + email + "'");
		}
		member.setFullName(request.nombreCompleto().trim());
		member.setEmail(email);
		member.setPlan(buscarPlan(request.planId()));
		return MiembroResponse.desde(member);
	}

	@Override
	@Transactional
	public MiembroResponse suspender(Long id) {
		Member member = buscar(id);
		member.setStatus(MemberStatus.SUSPENDED);
		return MiembroResponse.desde(member);
	}

	@Override
	@Transactional
	public MiembroResponse activar(Long id) {
		Member member = buscar(id);
		member.setStatus(MemberStatus.ACTIVE);
		return MiembroResponse.desde(member);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		Member member = buscar(id);
		long reservas = bookingRepository.countByMemberId(id);
		if (reservas > 0) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO, "No se puede eliminar el miembro '"
					+ member.getFullName() + "' porque tiene " + reservas + " reserva(s)");
		}
		memberRepository.delete(member); // cascade REMOVE borra tambien su cuenta
	}

	private Member buscar(Long id) {
		return memberRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("El miembro", id));
	}

	private MembershipPlan buscarPlan(Long planId) {
		return planRepository.findById(planId).orElseThrow(() -> RecursoNoEncontradoException.de("El plan", planId));
	}

	private ReglaNegocioException duplicado(String mensaje) {
		return new ReglaNegocioException(ReglaNegocioException.RN_11_UNICO, mensaje);
	}

}
