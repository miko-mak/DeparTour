package pl.mikomak.departour.event;

import java.time.LocalDateTime;

public record ReservationCreatedEvent(
        String reservationCode,
        String passengerEmail,
        String flightNumber,
        String locationFrom,
        String locationTo,
        String passengerSeat,
        LocalDateTime departureTime
    ) {
}
