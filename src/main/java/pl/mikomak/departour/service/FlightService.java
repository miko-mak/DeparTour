package pl.mikomak.departour.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.mikomak.departour.dto.FlightRequest;
import pl.mikomak.departour.dto.FlightResponse;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Reservation;
import pl.mikomak.departour.exception.FlightNotFoundException;
import pl.mikomak.departour.exception.InvalidFlightException;
import pl.mikomak.departour.exception.SeatCountConflictException;
import pl.mikomak.departour.mapper.FlightMapper;
import pl.mikomak.departour.repository.FlightRepository;
import pl.mikomak.departour.repository.ReservationRepository;
import pl.mikomak.departour.util.SeatNumerationUtil;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;
    private final ReservationRepository reservationRepository;

    public FlightService(FlightRepository flightRepository, FlightMapper flightMapper, ReservationRepository reservationRepository) {
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public FlightResponse createFlight(FlightRequest flightRequest) {
        this.validateFlight(flightRequest);

        Flight flight = this.flightMapper.mapToFlightEntity(flightRequest);
        Flight saved = this.flightRepository.save(flight);
        return this.flightMapper.mapToFlightResponse(saved);
    }

    @Transactional
    public void deleteFlight(Long flightId) {
        Flight flight = this.findFlightOrThrow(flightId);
        this.flightRepository.delete(flight);
    }

    @Transactional
    public void updateFlight(Long flightId, FlightRequest flightRequest) {
        Flight flightToUpdate = this.findFlightOrThrow(flightId);
        this.validateFlight(flightRequest);

        List<Reservation> reservations = this.reservationRepository.findAllByFlight(flightToUpdate);
        for (Reservation reservation : reservations) {
            String passengerSeat = reservation.getPassengerSeat();
            int seatNumber = SeatNumerationUtil.toSeatNumber(passengerSeat);

            if (flightRequest.totalSeats() < seatNumber) {
                throw new SeatCountConflictException("Cannot reduce total seats below reserved seat " + passengerSeat);
            }
        }

        Flight updated = this.flightMapper.setupFlightAttributes(flightToUpdate, flightRequest);
        this.flightRepository.save(updated);
    }

    public FlightResponse getById(Long flightId) {
        return this.flightMapper.mapToFlightResponse(this.findFlightOrThrow(flightId));
    }

    public List<FlightResponse> getAll() {
        return this.flightRepository.findAll().stream()
                .map(this.flightMapper::mapToFlightResponse)
                .toList();
    }

    public Flight findFlightOrThrow(Long flightId) {
        return this.flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with id " + flightId + " not found"));
    }

    private void validateFlight(FlightRequest flightRequest) {
        String locationFrom = flightRequest.locationFrom().trim();
        String locationTo = flightRequest.locationTo().trim();

        if (locationFrom.equalsIgnoreCase(locationTo)) {
            throw new InvalidFlightException("Location from and location to should be different");
        }
    }

}
