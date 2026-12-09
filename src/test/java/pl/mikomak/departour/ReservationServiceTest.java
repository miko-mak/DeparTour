package pl.mikomak.departour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import pl.mikomak.departour.dto.*;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.entity.Reservation;
import pl.mikomak.departour.entity.TripType;
import pl.mikomak.departour.event.ReservationCreatedEvent;
import pl.mikomak.departour.exception.*;
import pl.mikomak.departour.mapper.ReservationMapper;
import pl.mikomak.departour.repository.ReservationRepository;
import pl.mikomak.departour.service.FlightService;
import pl.mikomak.departour.service.PassengerService;
import pl.mikomak.departour.service.ReservationService;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    ReservationRepository reservationRepository;

    @Mock
    FlightService flightService;

    @Mock
    PassengerService passengerService;

    @Mock
    ReservationMapper reservationMapper;

    @Mock
    ApplicationEventPublisher eventPublisher;

    @InjectMocks
    ReservationService reservationService;

    @Test
    void shouldCreateReservationIfCorrect() {
        Passenger passenger = this.createTestPassenger();
        Flight flight = this.createTestFlight();
        flight.setDepartureTime(LocalDateTime.now().plusDays(1));

        Reservation reservation = new Reservation();
        ReservationResponse expected = new ReservationResponse(1L, "9THbHZV8QJ", null, null, "4A");

        when(this.passengerService.findPassengerOrThrow(1L)).thenReturn(passenger);
        when(this.flightService.findFlightOrThrow(1L)).thenReturn(flight);

        when(this.reservationMapper.createNewReservation(eq(passenger), eq(flight), anyString(), eq("4A")))
                .thenReturn(reservation);

        when(this.reservationRepository.save(reservation)).thenReturn(reservation);
        when(this.reservationMapper.mapToReservationResponse(reservation)).thenReturn(expected);

        ReservationRequest reservationRequest = new ReservationRequest(1L, 1L, "4a");
        ReservationResponse result = this.reservationService.createReservation(reservationRequest);

        assertEquals(expected, result);
        verify(this.reservationRepository).save(reservation);
        verify(this.eventPublisher).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void shouldThrowExceptionIfNewSeatIsEqualToCurrent() {
        String reservationCode = "9THbHZV8QJ";

        Passenger passenger = this.createTestPassenger();

        Flight flight = this.createTestFlight();
        flight.setDepartureTime(LocalDateTime.now().plusDays(1));

        Reservation reservation = new Reservation();
        reservation.setPassenger(passenger);
        reservation.setPassengerSeat("4A");
        reservation.setReservationCode(reservationCode);
        reservation.setFlight(flight);

        SeatChangeRequest seatChangeRequest = new SeatChangeRequest("Źdźbło", reservationCode, "4a");
        when(this.reservationRepository.findByReservationCode(reservationCode)).thenReturn(Optional.of(reservation));

        assertThrows(SeatAlreadyAssignedException.class, () -> {
           this.reservationService.changeSeat(seatChangeRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfCreateReservationAfterDeparture() {
        Passenger passenger = this.createTestPassenger();

        Flight flight = this.createTestFlight();
        flight.setDepartureTime(LocalDateTime.now().minusDays(1));

        when(this.flightService.findFlightOrThrow(1L)).thenReturn(flight);
        when(this.passengerService.findPassengerOrThrow(1L)).thenReturn(passenger);

        ReservationRequest reservationRequest = new ReservationRequest(1L, 1L, "4A");

        assertThrows(FlightAlreadyDepartedException.class, () -> {
            this.reservationService.createReservation(reservationRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfSeatOutOfRange() {
        Passenger passenger = this.createTestPassenger();

        Flight flight = this.createTestFlight();
        flight.setDepartureTime(LocalDateTime.now().plusDays(1));

        when(this.flightService.findFlightOrThrow(1L)).thenReturn(flight);
        when(this.passengerService.findPassengerOrThrow(1L)).thenReturn(passenger);

        ReservationRequest reservationRequest = new ReservationRequest(1L, 1L, "80B");

        assertThrows(SeatOutOfRangeException.class, () -> {
            this.reservationService.createReservation(reservationRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfWrongReservationCode() {
        ReservationLookupRequest reservationLookupRequest = new ReservationLookupRequest("1cAbr0cEUN", "Źdźbło");

        when(this.reservationRepository.findByReservationCode("1cAbr0cEUN")).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, () -> {
            this.reservationService.lookupReservation(reservationLookupRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfSeatAlreadyReserved() {
        String reservationCode = "9THbHZV8QJ";

        Passenger passenger = this.createTestPassenger();

        Flight flight = this.createTestFlight();
        flight.setDepartureTime(LocalDateTime.now().plusDays(1));

        Reservation reservation = new Reservation();
        reservation.setPassenger(passenger);
        reservation.setPassengerSeat("4B");
        reservation.setReservationCode(reservationCode);
        reservation.setFlight(flight);

        SeatChangeRequest seatChangeRequest = new SeatChangeRequest("Źdźbło", reservationCode, "4a");

        when(this.reservationRepository.findByReservationCode(reservationCode)).thenReturn(Optional.of(reservation));
        when(this.reservationRepository.existsByPassengerSeatAndFlight("4A", flight)).thenReturn(true);

        assertThrows(SeatAlreadyReservedException.class, () -> {
            this.reservationService.changeSeat(seatChangeRequest);
        });
    }

    private Passenger createTestPassenger() {
        Passenger passenger = new Passenger();
        passenger.setName("Jakub");
        passenger.setSurname("Źdźbło");
        passenger.setEmail("jakub.zdzblo1@gmail.com");
        passenger.setPhoneNumber("123456789");
        return passenger;
    }

    private Flight createTestFlight() {
        Flight flight = new Flight();
        flight.setTripType(TripType.ROUND_TRIP);
        flight.setFlightNumber("LO405");
        flight.setLocationFrom("Warszawa");
        flight.setLocationTo("Ateny");
        flight.setTotalSeats(300);
        flight.setFlightDurationInMinutes(180);
        return flight;
    }
}



