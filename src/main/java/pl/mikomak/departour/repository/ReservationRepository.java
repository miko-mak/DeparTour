package pl.mikomak.departour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Reservation;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByReservationCode(String code);
    boolean existsByPassengerSeatAndFlight(String passengerSeat, Flight flight);
    Optional<Reservation> findByReservationCode(String reservationCode);
}