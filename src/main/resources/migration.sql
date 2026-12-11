-- CoWorkHub: datos iniciales. Hibernate ejecuta este archivo al arrancar con ddl-auto=create.
-- Reglas: una sentencia por linea; fechas relativas a hoy (CURDATE()/NOW()); claves BCrypt ya codificadas.
-- Orden: cada fila se inserta despues de las filas a las que apunta su clave foranea.

-- Sedes (Centro abre 07:00-21:00, Norte 08:00-20:00)
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'CoWorkHub Centro', 'Bogotá', 'Carrera 7 # 32-16', '07:00:00', '21:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'CoWorkHub Norte', 'Medellín', 'Calle 10 # 43D-20', '08:00:00', '20:00:00');

-- Equipamiento
INSERT INTO equipment (id, name) VALUES (1, 'Proyector');
INSERT INTO equipment (id, name) VALUES (2, 'Pizarra');
INSERT INTO equipment (id, name) VALUES (3, 'Videoconferencia');
INSERT INTO equipment (id, name) VALUES (4, 'Monitor externo');

-- Salas (la 6 esta inactiva)
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 10, 50000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Oficina 101', 'PRIVATE_OFFICE', 4, 35000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Escritorio A1', 'DESK', 1, 10000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Sala Pacífico', 'MEETING_ROOM', 8, 45000.00, true, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Oficina 201', 'PRIVATE_OFFICE', 3, 30000.00, true, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (6, 'Escritorio B1', 'DESK', 1, 9000.00, false, 2);

-- Equipamiento de cada sala
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (4, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (6, 4);

-- Servicios adicionales
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Café', 5000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Impresión', 500.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Catering', 25000.00);

-- Planes (overage_discount es porcentaje 0-100: 20.00 = 20 %). Basico no incluye horas: todas se cobran como exceso.
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Básico', 0, 0.00, 2);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Profesional', 40, 10.00, 5);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Empresarial', 100, 20.00, 10);

-- Usuarios (claves BCrypt de admin123, recep123, ana123, luis123)
INSERT INTO user_accounts (id, username, password, role) VALUES (1, 'admin', '$2a$10$hyOzJhc7dMJHhQSJJNHvaeIJm6T8fXBerMqaXhTP9D3xdbKJ4nCQS', 'ADMIN');
INSERT INTO user_accounts (id, username, password, role) VALUES (2, 'recepcion', '$2a$10$UtTEdeRv58bmUxa2Bbkxl.ylV6/ErcxDusmZFvhxMNA33MeEkJVqO', 'RECEPTIONIST');
INSERT INTO user_accounts (id, username, password, role) VALUES (3, 'ana', '$2a$10$FlxD27keXL86oj5T7lgg4.ZYVZcE9vw24uMHGs959YKwVUELp2Tiu', 'MEMBER');
INSERT INTO user_accounts (id, username, password, role) VALUES (4, 'luis', '$2a$10$6CZaMeY9AYiBjs0FIqIYQ.xv9WMsBedvwjjYrrcdJ1grnkN5nXomO', 'MEMBER');

-- Miembros (Ana y Luis con cuenta; Carla, Diego y Elena sin cuenta; Elena SUSPENDED)
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (1, '1012345678', 'Ana Gómez', 'ana.gomez@example.com', 'ACTIVE', 2, 3);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (2, '1023456789', 'Luis Pérez', 'luis.perez@example.com', 'ACTIVE', 1, 4);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (3, '1034567890', 'Carla Ruiz', 'carla.ruiz@example.com', 'ACTIVE', 3, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (4, '1045678901', 'Diego Torres', 'diego.torres@example.com', 'ACTIVE', 1, NULL);
INSERT INTO members (id, document_number, full_name, email, status, plan_id, user_account_id) VALUES (5, '1056789012', 'Elena Vargas', 'elena.vargas@example.com', 'SUSPENDED', 2, NULL);

-- Costos segun RN-07 (mismo calculo que el codigo): room_cost = horas en exceso x tarifa x (1 - descuento/100).
-- Luis y Diego (Basico, 0 h incluidas, 0 %) pagan todas sus horas; Ana y Elena (Profesional, 40 h) y Carla (Empresarial, 100 h)
-- no superan sus horas incluidas en ningun mes, asi que su room_cost es 0.00. total_cost = room_cost + services_cost.
-- Reservas futuras activas. Las salas 2, 3 y 5 solo tienen la reserva de su escenario, asi nunca se cruzan.
-- escenario 5: CONFIRMED que empieza en 30 horas (Ana, Oficina 101)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (1, NOW() + INTERVAL 30 HOUR, NOW() + INTERVAL 31 HOUR, 2, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, 2, 1);
-- escenario 6: CONFIRMED que empieza en 5 horas (Luis, Oficina 201)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (2, NOW() + INTERVAL 5 HOUR, NOW() + INTERVAL 6 HOUR, 2, 'CONFIRMED', 30000.00, 0.00, 30000.00, 0.00, 5, 2);
-- escenario 7: CONFIRMED que empieza en 90 minutos (Carla, Escritorio A1)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (3, NOW() + INTERVAL 90 MINUTE, NOW() + INTERVAL 150 MINUTE, 1, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00, 3, 3);
-- escenario 3: PENDING manana 09:00-10:00 en la Sala Pacifico, libre el resto del dia (reservar 10:00-11:00 debe dar 201)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (4, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), 4, 'PENDING', 45000.00, 0.00, 45000.00, 0.00, 4, 4);
-- escenario 11: la Sala Andes (activa) tiene reservas futuras CONFIRMED y PENDING, no se puede eliminar
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (5, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '16:00:00'), 6, 'CONFIRMED', 0.00, 30000.00, 30000.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (6, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '12:00:00'), 8, 'PENDING', 0.00, 0.00, 0.00, 0.00, 1, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (7, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '10:30:00'), 3, 'PENDING', 75000.00, 0.00, 75000.00, 0.00, 1, 2);

-- Reservas pasadas COMPLETED
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (8, TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '11:00:00'), 5, 'COMPLETED', 0.00, 150000.00, 150000.00, 0.00, 1, 1);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (9, TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:00:00'), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '15:00:00'), 3, 'COMPLETED', 70000.00, 0.00, 70000.00, 0.00, 2, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (10, TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '13:00:00'), 6, 'COMPLETED', 0.00, 20000.00, 20000.00, 0.00, 4, 3);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (11, TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '12:00:00'), 1, 'COMPLETED', 0.00, 0.00, 0.00, 0.00, 3, 5);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (12, TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:00:00'), 1, 'COMPLETED', 9000.00, 0.00, 9000.00, 0.00, 6, 4);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (13, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '15:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '17:00:00'), 2, 'COMPLETED', 0.00, 10000.00, 10000.00, 0.00, 5, 1);

-- Reservas pasadas CANCELLED
-- escenario 8: reserva CANCELLED (Luis, Sala Andes)
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (14, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '11:00:00'), 4, 'CANCELLED', 50000.00, 0.00, 50000.00, 0.00, 1, 2);
INSERT INTO bookings (id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee, room_id, member_id) VALUES (15, TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '16:00:00'), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '17:30:00'), 2, 'CANCELLED', 0.00, 0.00, 0.00, 0.00, 4, 5);

-- Items de reserva (servicios adicionales con el precio aplicado)
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (1, 6, 5000.00, 5, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (2, 5, 5000.00, 8, 1);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (3, 5, 25000.00, 8, 3);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (4, 40, 500.00, 10, 2);
INSERT INTO booking_items (id, quantity, applied_unit_price, booking_id, additional_service_id) VALUES (5, 2, 5000.00, 13, 1);
