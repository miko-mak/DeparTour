package pl.mikomak.departour.event;

import java.time.LocalDateTime;

public record ReservationCancelledEvent(
        String passengerEmail,
        String flightNumber,
        String locationFrom,
        String locationTo,
        LocalDateTime departureTime
    ) {
}