package pl.mikomak.departour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.mikomak.departour.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, Long> { }
