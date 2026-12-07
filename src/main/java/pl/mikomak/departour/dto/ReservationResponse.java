package pl.mikomak.departour.dto;

public record ReservationResponse(
        Long reservationId,
        String reservationCode,
        PassengerResponse passenger,
        FlightResponse flight,
        String passengerSeat
    ) {
}
