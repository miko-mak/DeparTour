package pl.mikomak.departour.event;

import java.time.LocalDateTime;

public record PassengerSeatChangedEvent(
        String passengerEmail,
        String flightNumber,
        String locationFrom,
        String locationTo,
        String previousSeat,
        String newSeat,
        LocalDateTime departureTime
    ) {
}