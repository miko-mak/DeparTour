package pl.mikomak.departour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.mikomak.departour.entity.Passenger;

import java.util.Optional;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {
    boolean existsByEmail(String email);
}
