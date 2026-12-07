package pl.mikomak.departour.mapper;

import org.springframework.stereotype.Component;
import pl.mikomak.departour.dto.*;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.entity.Reservation;

@Component
public class ReservationMapper {

    private final PassengerMapper passengerMapper;
    private final FlightMapper flightMapper;

    public ReservationMapper(PassengerMapper passengerMapper, FlightMapper flightMapper) {
        this.passengerMapper = passengerMapper;
        this.flightMapper = flightMapper;
    }

    public ReservationResponse mapToReservationResponse(Reservation reservation) {
        PassengerResponse passengerResponse = this.passengerMapper.mapToPassengerResponse(reservation.getPassenger());
        FlightResponse flightResponse = this.flightMapper.mapToFlightResponse(reservation.getFlight());

        return new ReservationResponse(
                reservation.getReservationId(),
                reservation.getReservationCode(),
                passengerResponse,
                flightResponse,
                reservation.getPassengerSeat()
        );
    }

    public Reservation createNewReservation(
            Passenger passenger,
            Flight flight,
            String reservationCode,
            String passengerSeat
    ) {
        Reservation reservation = new Reservation();
        reservation.setPassenger(passenger);
        reservation.setFlight(flight);
        reservation.setPassengerSeat(passengerSeat);
        reservation.setReservationCode(reservationCode);
        return reservation;
    }


    public Reservation changeSeat(Reservation reservation, String passengerSeat) {
        reservation.setPassengerSeat(passengerSeat);
        return reservation;
    }

}
