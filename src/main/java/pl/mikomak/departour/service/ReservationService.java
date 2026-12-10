package pl.mikomak.departour.service;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import pl.mikomak.departour.dto.*;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.entity.Reservation;
import pl.mikomak.departour.event.PassengerSeatChangedEvent;
import pl.mikomak.departour.event.ReservationCancelledEvent;
import pl.mikomak.departour.event.ReservationCreatedEvent;
import pl.mikomak.departour.exception.*;
import pl.mikomak.departour.mapper.ReservationMapper;
import pl.mikomak.departour.repository.ReservationRepository;
import pl.mikomak.departour.util.FlightOverlapsUtil;
import pl.mikomak.departour.util.GeneratorUtil;
import pl.mikomak.departour.util.SeatNumerationUtil;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ReservationService {

    private final static Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final PassengerService passengerService;
    private final FlightService flightService;
    private final ApplicationEventPublisher eventPublisher;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationMapper reservationMapper,
            PassengerService passengerService,
            FlightService flightService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
        this.passengerService = passengerService;
        this.flightService = flightService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest reservationRequest) {
        Passenger passenger = this.passengerService.findPassengerOrThrow(reservationRequest.passengerId());
        Flight flight = this.flightService.findFlightOrThrow(reservationRequest.flightId());

        if (flight.hasDeparted()) {
            throw new FlightAlreadyDepartedException("This flight has already departed");
        }

        if (this.reservationRepository.existsByPassengerAndFlight(passenger, flight)) {
            throw new DuplicateReservationException("You already booked this flight");
        }

        this.validateFlightOverlaps(passenger, flight);

        String selectedSeat = reservationRequest.passengerSeat().toUpperCase(Locale.ROOT);
        this.validateSeat(flight, selectedSeat);

        String reservationCode = this.generateReservationCode();
        Reservation reservation = this.reservationMapper.createNewReservation(passenger, flight, reservationCode, selectedSeat);
        Reservation saved = this.reservationRepository.save(reservation);

        this.eventPublisher.publishEvent(new ReservationCreatedEvent(
                reservationCode,
                passenger.getEmail(),
                flight.getFlightNumber(),
                flight.getLocationFrom(),
                flight.getLocationTo(),
                selectedSeat,
                flight.getDepartureTime())
        );

        log.info("Created reservation with id {}", saved.getReservationId());
        return this.reservationMapper.mapToReservationResponse(saved);
    }

    @Transactional
    public ReservationResponse lookupReservation(ReservationLookupRequest reservationLookupRequest) {
        String surname = reservationLookupRequest.passengerSurname();
        String reservationCode = reservationLookupRequest.reservationCode();
        Reservation reservation = this.getReservationBySurnameAndCode(surname, reservationCode);
        return this.reservationMapper.mapToReservationResponse(reservation);
    }

    @Transactional
    public void cancelReservation(ReservationLookupRequest reservationLookupRequest) {
        String surname = reservationLookupRequest.passengerSurname();
        String reservationCode = reservationLookupRequest.reservationCode();

        Reservation reservation = this.getReservationBySurnameAndCode(surname, reservationCode);
        Flight flight = reservation.getFlight();

        if (flight.hasDeparted()) {
            throw new FlightAlreadyDepartedException("Cannot cancel reservation after flight departed");
        }

        this.eventPublisher.publishEvent(new ReservationCancelledEvent(
                reservation.getPassenger().getEmail(),
                flight.getFlightNumber(),
                flight.getLocationFrom(),
                flight.getLocationTo(),
                flight.getDepartureTime())
        );

        log.info("Cancelled reservation with id {}", reservation.getReservationId());
        this.reservationRepository.delete(reservation);
    }

    @Transactional
    public void changeSeat(SeatChangeRequest seatChangeRequest) {
        Reservation reservation = this.getReservationBySurnameAndCode(seatChangeRequest.passengerSurname(), seatChangeRequest.reservationCode());
        Flight flight = reservation.getFlight();

        if (flight.hasDeparted()) {
            throw new FlightAlreadyDepartedException("Cannot change seat, flight already departed");
        }

        String previousSeat = reservation.getPassengerSeat();
        String newSeat = seatChangeRequest.newSeat().toUpperCase(Locale.ROOT);

        if (newSeat.equals(previousSeat)) {
            throw new SeatAlreadyAssignedException("You already reserved this seat");
        }

        this.validateSeat(flight, newSeat);
        reservation.setPassengerSeat(newSeat);

        this.eventPublisher.publishEvent(new PassengerSeatChangedEvent(
                reservation.getPassenger().getEmail(),
                flight.getFlightNumber(),
                flight.getLocationFrom(),
                flight.getLocationTo(),
                previousSeat,
                newSeat,
                flight.getDepartureTime())
        );

        log.info("Changed seat for reservation with id {} on flight {}", reservation.getReservationId(), flight.getFlightNumber());
        this.reservationRepository.save(reservation);
    }

    private Reservation getReservationBySurnameAndCode(String providedSurname, String reservationCode) {
        Optional<Reservation> optionalReservation = this.reservationRepository.findByReservationCode(reservationCode);
        if (optionalReservation.isPresent()) {

            Reservation reservation = optionalReservation.get();
            String requiredSurname = reservation.getPassenger().getSurname();

            if (providedSurname.equalsIgnoreCase(requiredSurname)) {
                return reservation;
            }
        }

        throw new ReservationNotFoundException("No reservation found");
    }

    private void validateSeat(Flight flight, String seat) {
        int totalSeats = flight.getTotalSeats();
        int seatNumber = SeatNumerationUtil.toSeatNumber(seat);

        if (seatNumber > totalSeats) {
            throw new SeatOutOfRangeException("Seat number " + seat + " not found");
        }

        if (this.reservationRepository.existsByPassengerSeatAndFlight(seat, flight)) {
            throw new SeatAlreadyReservedException("This seat is already reserved");
        }
    }

    private void validateFlightOverlaps(Passenger passenger, Flight flight) {
        List<Reservation> reservations = this.reservationRepository.findAllByPassenger(passenger);
        for (Reservation reservation : reservations) {
            Flight otherFlight = reservation.getFlight();
            if (FlightOverlapsUtil.hasTimeConflict(flight, otherFlight)) {
                throw new FlightTimeConflictException("Flight overlaps with your existing flight: " + otherFlight.getFlightNumber());
            }
        }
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
