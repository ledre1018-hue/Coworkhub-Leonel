package com.coworkhub.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.persistence.entity.Member;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.AdditionalServiceRepository;
import com.coworkhub.persistence.repository.BookingRepository;
import com.coworkhub.persistence.repository.EquipmentRepository;
import com.coworkhub.persistence.repository.LocationRepository;
import com.coworkhub.persistence.repository.MemberRepository;
import com.coworkhub.persistence.repository.MembershipPlanRepository;
import com.coworkhub.persistence.repository.RoomRepository;
import com.coworkhub.persistence.repository.UserAccountRepository;

/** Comprueba que import.sql se cargo con los datos minimos pedidos. */
@SpringBootTest
@Transactional
class ImportSqlDataTest {

	private final LocationRepository locations;
	private final EquipmentRepository equipment;
	private final RoomRepository rooms;
	private final AdditionalServiceRepository services;
	private final MembershipPlanRepository plans;
	private final MemberRepository members;
	private final UserAccountRepository users;
	private final BookingRepository bookings;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	ImportSqlDataTest(LocationRepository locations, EquipmentRepository equipment, RoomRepository rooms,
			AdditionalServiceRepository services, MembershipPlanRepository plans, MemberRepository members,
			UserAccountRepository users, BookingRepository bookings, PasswordEncoder passwordEncoder) {
		this.locations = locations;
		this.equipment = equipment;
		this.rooms = rooms;
		this.services = services;
		this.plans = plans;
		this.members = members;
		this.users = users;
		this.bookings = bookings;
		this.passwordEncoder = passwordEncoder;
	}

	@Test
	void cargaLasCantidadesMinimas() {
		assertThat(locations.count()).isGreaterThanOrEqualTo(2);
		assertThat(equipment.count()).isGreaterThanOrEqualTo(4);
		assertThat(rooms.count()).isGreaterThanOrEqualTo(6);
		assertThat(rooms.findAll()).filteredOn(r -> !r.isActive()).hasSize(1);
		assertThat(rooms.findAll()).allSatisfy(r -> assertThat(r.getEquipment()).isNotEmpty());
		assertThat(services.count()).isGreaterThanOrEqualTo(3);
		assertThat(plans.count()).isGreaterThanOrEqualTo(3);
		assertThat(members.count()).isGreaterThanOrEqualTo(5);
		assertThat(members.findByStatus(MemberStatus.SUSPENDED)).hasSize(1);
		assertThat(members.findAll()).filteredOn(m -> m.getUserAccount() == null).hasSizeGreaterThanOrEqualTo(2);
		assertThat(users.count()).isGreaterThanOrEqualTo(4);
		assertThat(bookings.count()).isGreaterThanOrEqualTo(15);
		for (BookingStatus status : BookingStatus.values()) {
			assertThat(bookings.findByStatus(status)).as("reservas %s", status).isNotEmpty();
		}
		assertThat(bookings.findAll()).anySatisfy(b -> assertThat(b.getItems()).isNotEmpty());
	}

	@Test
	void anaYLuisEstanVinculadosASuMiembro() {
		Member ana = members.findByFullNameContainingIgnoreCase("Ana Gómez").getFirst();
		assertThat(ana.getUserAccount().getUsername()).isEqualTo("ana");
		Member luis = members.findByFullNameContainingIgnoreCase("Luis").getFirst();
		assertThat(luis.getUserAccount().getUsername()).isEqualTo("luis");
	}

	@Test
	void lasClavesDeLosCuatroUsuariosSonBCryptYCoinciden() {
		Map<String, Role> roles = Map.of("leonel", Role.ADMIN, "recepcion", Role.RECEPTIONIST, "ana", Role.MEMBER,
				"luis", Role.MEMBER);
		Map<String, String> claves = Map.of("leonel", "leo1018", "recepcion", "recep123", "ana", "ana123", "luis",
				"luis123");
		claves.forEach((username, clave) -> {
			UserAccount user = users.findByUsername(username).orElseThrow();
			assertThat(user.getPassword()).startsWith("$2").isNotEqualTo(clave);
			assertThat(passwordEncoder.matches(clave, user.getPassword())).as("clave de %s", username).isTrue();
			assertThat(user.getRole()).isEqualTo(roles.get(username));
		});
	}

}
