CREATE TABLE passenger(
    passenger_id bigint generated always as identity primary key,
    name varchar(60) not null,
    surname varchar(60) not null,
    email varchar(255) not null unique,
    phone_number varchar(20) not null
);

CREATE TABLE flight(
    flight_id bigint generated always as identity primary key,
    trip_type varchar(15) not null,
    flight_number varchar(20) not null,
    location_from varchar(100) not null,
    location_to varchar(100) not null,
    total_seats int not null,
    flight_duration_in_minutes int not null,
    departure_time timestamp not null
);

CREATE TABLE reservation(
    reservation_id bigint generated always as identity primary key,
    reservation_code varchar(10) not null unique,
    passenger_id bigint references passenger(passenger_id) not null,
    flight_id bigint references flight(flight_id) not null,
    passenger_seat varchar(6) not null,
    unique (flight_id, passenger_seat)
);
