package pl.mikomak.departour.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.mikomak.departour.dto.ReservationLookupRequest;
import pl.mikomak.departour.dto.ReservationRequest;
import pl.mikomak.departour.dto.ReservationResponse;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.entity.Reservation;
import pl.mikomak.departour.exception.FlightAlreadyDepartedException;
import pl.mikomak.departour.exception.ReservationNotFoundException;
import pl.mikomak.departour.exception.SeatAlreadyReservedException;
import pl.mikomak.departour.exception.SeatOutOfRangeException;
import pl.mikomak.departour.mapper.ReservationMapper;
import pl.mikomak.departour.repository.ReservationRepository;
import pl.mikomak.departour.util.GeneratorUtil;
import pl.mikomak.departour.util.SeatNumerationUtil;

import java.util.Locale;
import java.util.Optional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final PassengerService passengerService;
    private final FlightService flightService;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationMapper reservationMapper,
            PassengerService passengerService,
            FlightService flightService
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.passengerService = passengerService;
        this.flightService = flightService;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest reservationRequest) {
        Passenger passenger = this.passengerService.findPassengerOrThrow(reservationRequest.passengerId());
        Flight flight = this.flightService.findFlightOrThrow(reservationRequest.flightId());

        if (flight.hasDeparted()) {
            throw new FlightAlreadyDepartedException("This flight has already departed");
        }

        String selectedSeat = reservationRequest.passengerSeat().toUpperCase(Locale.ROOT);
        int selectedSeatNumber = SeatNumerationUtil.toSeatNumber(selectedSeat);
        int totalSeats = flight.getTotalSeats();

        if (selectedSeatNumber > totalSeats) {
            throw new SeatOutOfRangeException("There is no seat that matches " + selectedSeat);
        }

        if (this.reservationRepository.existsByPassengerSeatAndFlight(selectedSeat, flight)) {
            throw new SeatAlreadyReservedException("This seat is already reserved, please pick another one");
        }

        String reservationCode = this.generateReservationCode();
        Reservation reservation = this.reservationMapper.createNewReservation(passenger, flight, reservationCode, selectedSeat);
        Reservation saved = this.reservationRepository.save(reservation);
        return this.reservationMapper.mapToReservationResponse(saved);
    }

    @Transactional
    public ReservationResponse lookupReservation(ReservationLookupRequest reservationLookupRequest) {
        Reservation reservation = this.getReservationBySurnameAndCode(reservationLookupRequest);
        return this.reservationMapper.mapToReservationResponse(reservation);
    }

    @Transactional
    public void cancelReservation(ReservationLookupRequest reservationLookupRequest) {
        Reservation reservation = this.getReservationBySurnameAndCode(reservationLookupRequest);
        if (reservation.getFlight().hasDeparted()) {
            throw new FlightAlreadyDepartedException("Cannot cancel reservation after flight departed");
        }

        this.reservationRepository.delete(reservation);
    }

    private Reservation getReservationBySurnameAndCode(ReservationLookupRequest reservationLookupRequest) {
        Optional<Reservation> optionalReservation = this.reservationRepository.findByReservationCode(reservationLookupRequest.reservationCode());
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();

            String surnameFromRequest = reservationLookupRequest.passengerSurname();
            String requiredSurname = reservation.getPassenger().getSurname();

            if (surnameFromRequest.equalsIgnoreCase(requiredSurname)) {
                return reservation;
            }
        }

        throw new ReservationNotFoundException("No reservation found");
    }

    private String generateReservationCode() {
        int tries = 5; // max 5 tries to generate different code if previous exists in the db

        for (int i = 0; i < tries; i++) {
            String reservationCode = GeneratorUtil.generateRandomCode();
            if (!this.reservationRepository.existsByReservationCode(reservationCode)) {
                return reservationCode;
            }
        }

        throw new IllegalStateException("Cannot generate reservation code, please try again");
    }

}
