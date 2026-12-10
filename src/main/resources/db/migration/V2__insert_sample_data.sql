INSERT INTO passenger (name, surname, email, phone_number) VALUES
('Janusz', 'Kowalski', 'janusz.kowalski@example.test', '+447700900001'),
('Anna', 'Nowak', 'anna.nowak@example.test', '+447700900002'),
('Piotr', 'Wiśniewski', 'piotr.wisniewski@example.test', '+447700900003'),
('Katarzyna', 'Wójcik', 'katarzyna.wojcik@example.test', '+447700900004'),
('Hanna', 'Kwiatkowska', 'hanna.kwiatkowska@example.test', '+447700900005'),
('Tomasz', 'Lewandowski', 'tomasz.lewandowski@example.test', '+447700900006');

INSERT INTO flight (trip_type, flight_number, location_from, location_to, total_seats, flight_duration_in_minutes, departure_time) VALUES
('ONE_WAY', 'LO281', 'Warszawa', 'Londyn', 180, 150, '2027-01-15 08:30:00'),
('ONE_WAY', 'LO282', 'Londyn', 'Warszawa', 180, 150, '2027-01-22 18:40:00'),
('ROUND_TRIP', 'FR1902', 'Kraków', 'Barcelona', 189, 165, '2027-02-03 06:15:00'),
('ONE_WAY', 'W61305', 'Gdańsk', 'Oslo', 186, 95, '2027-02-10 12:00:00'),
('ROUND_TRIP', 'LO379', 'Warszawa', 'Ateny', 156, 180, '2027-03-05 10:20:00'),
('ONE_WAY', 'LO331', 'Warszawa', 'Paryż', 150, 135, '2026-11-20 07:00:00'),
('ONE_WAY', 'LO145', 'Wrocław', 'Rzym', 174, 140, '2027-04-12 14:30:00');

INSERT INTO reservation (reservation_code, passenger_id, flight_id, passenger_seat)
SELECT r.reservation_code, p.passenger_id, f.flight_id, r.passenger_seat
FROM (VALUES
    ('Kx7Pq2LmZa', 'janusz.kowalski@example.test', 'LO281', '12A'),
    ('Rt9Wn4BvHe', 'janusz.kowalski@example.test', 'LO282', '14C'),
    ('Gh2Ys8NcQd', 'anna.nowak@example.test', 'LO281', '12B'),
    ('Mp5Tz3XkLf', 'piotr.wisniewski@example.test', 'FR1902', '3F'),
    ('Wd8Lr6JqVs', 'katarzyna.wojcik@example.test', 'LO379', '20D'),
    ('Bn4Hc7SxTe', 'hanna.kwiatkowska@example.test', 'W61305', '1A'),
    ('Zq3Fm9KpYu', 'janusz.kowalski@example.test', 'LO331', '5A')
) AS r (reservation_code, email, flight_number, passenger_seat)
JOIN passenger p ON p.email = r.email
JOIN flight f ON f.flight_number = r.flight_number;