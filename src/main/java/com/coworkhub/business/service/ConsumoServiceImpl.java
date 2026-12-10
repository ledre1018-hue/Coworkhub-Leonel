package com.coworkhub.business.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.business.exception.RecursoNoEncontradoException;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.presentation.dto.ConsumoResponse;

@Service
@Transactional(readOnly = true)
public class ConsumoServiceImpl implements ConsumoService {

	private final MemberRepository memberRepository;
	private final BookingRepository bookingRepository;

	public ConsumoServiceImpl(MemberRepository memberRepository, BookingRepository bookingRepository) {
		this.memberRepository = memberRepository;
		this.bookingRepository = bookingRepository;
	}

	@Override
	public ConsumoResponse consumoMensual(Long miembroId, YearMonth mes) {
		Member member = memberRepository.findById(miembroId)
			.orElseThrow(() -> RecursoNoEncontradoException.de("El miembro", miembroId));
		List<Booking> delMes = bookingRepository.findByMemberIdAndPeriodo(miembroId, mes.atDay(1).atStartOfDay(),
				mes.plusMonths(1).atDay(1).atStartOfDay());

		int incluidas = member.getPlan().getIncludedHoursPerMonth();
		BigDecimal consumidas = ReglasConsumo.horasConsumidas(delMes);
		BigDecimal exceso = consumidas.subtract(BigDecimal.valueOf(incluidas)).max(BigDecimal.ZERO).setScale(2);
		BigDecimal totalSalas = sumar(delMes, ReglasConsumo::vigente, Booking::getRoomCost);
		BigDecimal totalServicios = sumar(delMes, ReglasConsumo::vigente, Booking::getServicesCost);
		BigDecimal cargos = sumar(delMes, b -> !ReglasConsumo.vigente(b), Booking::getCancellationFee);
		long cantidad = delMes.stream().filter(ReglasConsumo::consumeHoras).count();

		return new ConsumoResponse(miembroId, mes.toString(), incluidas, consumidas, exceso, totalSalas,
				totalServicios, cargos, cantidad);
	}

	private static BigDecimal sumar(List<Booking> bookings, Predicate<Booking> filtro,
			Function<Booking, BigDecimal> valor) {
		return bookings.stream().filter(filtro).map(valor).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
	}

}
