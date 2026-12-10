package com.coworkhub.business.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.business.exception.ReglaNegocioException;
import com.coworkhub.persistence.entity.MembershipPlan;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.presentation.dto.PlanRequest;
import com.coworkhub.presentation.dto.PlanResponse;

@Service
@Transactional(readOnly = true)
public class PlanServiceImpl implements PlanService {

	private final MembershipPlanRepository planRepository;
	private final MemberRepository memberRepository;

	public PlanServiceImpl(MembershipPlanRepository planRepository, MemberRepository memberRepository) {
		this.planRepository = planRepository;
		this.memberRepository = memberRepository;
	}

	@Override
	public List<PlanResponse> listar() {
		return planRepository.findAll().stream().map(PlanResponse::desde).toList();
	}

	@Override
	public PlanResponse obtener(Long id) {
		return PlanResponse.desde(buscar(id));
	}

	@Override
	@Transactional
	public PlanResponse crear(PlanRequest request) {
		String nombre = request.nombre().trim();
		if (planRepository.existsByName(nombre)) {
			throw duplicado(nombre);
		}
		MembershipPlan plan = new MembershipPlan();
		copiar(request, nombre, plan);
		return PlanResponse.desde(planRepository.save(plan));
	}

	@Override
	@Transactional
	public PlanResponse actualizar(Long id, PlanRequest request) {
		MembershipPlan plan = buscar(id);
		String nombre = request.nombre().trim();
		if (planRepository.existsByNameAndIdNot(nombre, id)) {
			throw duplicado(nombre);
		}
		copiar(request, nombre, plan);
		return PlanResponse.desde(plan);
	}

	@Override
	@Transactional
	public void eliminar(Long id) {
		MembershipPlan plan = buscar(id);
		long miembros = memberRepository.countByPlanId(id);
		if (miembros > 0) {
			throw new ReglaNegocioException(ReglaNegocioException.RN_12_EN_USO,
					"No se puede eliminar el plan '" + plan.getName() + "' porque tiene " + miembros + " miembro(s)");
		}
		planRepository.delete(plan);
	}

	private MembershipPlan buscar(Long id) {
		return planRepository.findById(id).orElseThrow(() -> RecursoNoEncontradoException.de("El plan", id));
	}

	private void copiar(PlanRequest request, String nombre, MembershipPlan plan) {
		plan.setName(nombre);
		plan.setIncludedHoursPerMonth(request.horasIncluidasMes());
		plan.setOverageDiscount(request.descuentoExcedente());
		plan.setMaxActiveBookings(request.maxReservasActivas());
	}

	private ReglaNegocioException duplicado(String nombre) {
		return new ReglaNegocioException(ReglaNegocioException.RN_11_UNICO,
				"Ya existe un plan con el nombre '" + nombre + "'");
	}

}
