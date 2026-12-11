# 03 · Modelo entidad-relación

Hibernate genera el esquema a partir de las entidades JPA de `persistence/entity` (`spring.jpa.hibernate.ddl-auto=create`),
y `src/main/resources/import.sql` carga los datos. Hay **9 entidades con tabla propia** y una **tabla intermedia**,
`room_equipment`, para la relación muchos a muchos entre salas y equipamiento.

| Tabla | Entidad | Descripción |
|---|---|---|
| `locations` | `Location` | Sedes |
| `rooms` | `Room` | Salas |
| `equipment` | `Equipment` | Equipamientos |
| `room_equipment` | (`@ManyToMany` de `Room`) | Equipamiento de cada sala |
| `additional_services` | `AdditionalService` | Servicios adicionales |
| `membership_plans` | `MembershipPlan` | Planes |
| `user_accounts` | `UserAccount` | Cuentas de usuario |
| `members` | `Member` | Miembros |
| `bookings` | `Booking` | Reservas |
| `booking_items` | `BookingItem` | Servicios adicionales de cada reserva |

## Diagrama

```mermaid
erDiagram
    locations ||--o{ rooms : "tiene"
    rooms ||--o{ room_equipment : ""
    equipment ||--o{ room_equipment : ""
    rooms ||--o{ bookings : "se reserva en"
    members ||--o{ bookings : "hace"
    membership_plans ||--o{ members : "suscribe"
    user_accounts |o--o| members : "accede como"
    bookings ||--o{ booking_items : "incluye"
    additional_services ||--o{ booking_items : "se cobra en"

    locations {
        BIGINT id PK
        VARCHAR(100) name "NOT NULL"
        VARCHAR(100) city "NOT NULL"
        VARCHAR(200) address "NOT NULL"
        TIME opening_time "NOT NULL"
        TIME closing_time "NOT NULL"
    }
    rooms {
        BIGINT id PK
        VARCHAR(100) name "NOT NULL, UK(name, location_id)"
        ENUM type "RoomType, NOT NULL"
        INT capacity "NOT NULL"
        DECIMAL(12_2) hourly_rate "NOT NULL"
        BIT(1) active "NOT NULL"
        BIGINT location_id FK "NOT NULL"
    }
    equipment {
        BIGINT id PK
        VARCHAR(100) name "NOT NULL, UNIQUE"
    }
    room_equipment {
        BIGINT room_id PK, FK
        BIGINT equipment_id PK, FK
    }
    additional_services {
        BIGINT id PK
        VARCHAR(100) name "NOT NULL, UNIQUE"
        DECIMAL(12_2) unit_price "NOT NULL"
    }
    membership_plans {
        BIGINT id PK
        VARCHAR(100) name "NOT NULL, UNIQUE"
        INT included_hours_per_month "NOT NULL"
        DECIMAL(5_2) overage_discount "NOT NULL, porcentaje 0-100"
        INT max_active_bookings "NOT NULL"
    }
    user_accounts {
        BIGINT id PK
        VARCHAR(50) username "NOT NULL, UNIQUE"
        VARCHAR(100) password "NOT NULL, BCrypt"
        ENUM role "Role, NOT NULL"
    }
    members {
        BIGINT id PK
        VARCHAR(20) document_number "NOT NULL, UNIQUE"
        VARCHAR(150) full_name "NOT NULL"
        VARCHAR(150) email "NOT NULL, UNIQUE"
        ENUM status "MemberStatus, NOT NULL"
        BIGINT plan_id FK "NOT NULL"
        BIGINT user_account_id FK "NULL, UNIQUE"
    }
    bookings {
        BIGINT id PK
        DATETIME(6) start_time "NOT NULL"
        DATETIME(6) end_time "NOT NULL"
        INT attendees "NOT NULL"
        ENUM status "BookingStatus, NOT NULL"
        DECIMAL(12_2) room_cost "NOT NULL"
        DECIMAL(12_2) services_cost "NOT NULL"
        DECIMAL(12_2) total_cost "NOT NULL"
        DECIMAL(12_2) cancellation_fee "NOT NULL"
        BIT(1) late_cancellation "NOT NULL, default false"
        BIGINT room_id FK "NOT NULL"
        BIGINT member_id FK "NOT NULL"
    }
    booking_items {
        BIGINT id PK
        INT quantity "NOT NULL"
        DECIMAL(12_2) applied_unit_price "NOT NULL"
        BIGINT booking_id FK "NOT NULL"
        BIGINT additional_service_id FK "NOT NULL"
    }
```

Los tipos son los que Hibernate crea en MySQL 8.4 (comprobados en `information_schema`). En el diagrama, `DECIMAL(12_2)` significa `DECIMAL(12,2)`: Mermaid no admite comas dentro del tipo.

## Relaciones y cardinalidades

| Relación | Cardinalidad | Clave foránea | Notas |
|---|---|---|---|
| Sede → Salas | 1 a 0..N | `rooms.location_id` → `locations.id` | Una sede con salas no se puede eliminar (RN-12). |
| Sala ↔ Equipamiento | N a M | `room_equipment.room_id`, `room_equipment.equipment_id` | Un equipamiento asignado a alguna sala no se puede eliminar (RN-12). |
| Sala → Reservas | 1 a 0..N | `bookings.room_id` → `rooms.id` | Una sala con reservas no se puede eliminar (RN-12). |
| Plan → Miembros | 1 a 0..N | `members.plan_id` → `membership_plans.id` | Un plan con miembros no se puede eliminar (RN-12). |
| Miembro → Cuenta de usuario | 0..1 a 0..1 | `members.user_account_id` → `user_accounts.id` (única) | Las cuentas del personal no tienen miembro; al eliminar un miembro se elimina su cuenta (cascade). |
| Miembro → Reservas | 1 a 0..N | `bookings.member_id` → `members.id` | Un miembro con reservas no se puede eliminar (RN-12). |
| Reserva → Ítems | 1 a 0..N | `booking_items.booking_id` → `bookings.id` | Los ítems pertenecen a la reserva (cascade ALL y orphanRemoval). |
| Servicio adicional → Ítems | 1 a 0..N | `booking_items.additional_service_id` → `additional_services.id` | Un servicio usado en reservas no se puede eliminar (RN-12). |

## Enumeraciones

Se guardan por nombre (`@Enumerated(EnumType.STRING)`); en MySQL, Hibernate crea columnas `ENUM(...)` con estos valores.

| Enum | Columna | Valores |
|---|---|---|
| `RoomType` | `rooms.type` | `MEETING_ROOM`, `PRIVATE_OFFICE`, `DESK` |
| `MemberStatus` | `members.status` | `ACTIVE`, `SUSPENDED` |
| `BookingStatus` | `bookings.status` | `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| `Role` | `user_accounts.role` | `ADMIN`, `RECEPTIONIST`, `MEMBER` |

## Restricciones únicas (RN-11)

- `rooms (name, location_id)`, constraint `uk_rooms_name_location`: nombre de sala único dentro de la sede.
- `equipment.name`, `additional_services.name`, `membership_plans.name`.
- `members.document_number`, `members.email`, `members.user_account_id`.
- `user_accounts.username`.

Además de la restricción en la base, los servicios validan estas reglas antes de guardar y responden `409 RN-11`.
