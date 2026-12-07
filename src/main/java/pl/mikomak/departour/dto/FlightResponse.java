package pl.mikomak.departour.dto;

import pl.mikomak.departour.entity.TripType;

import java.time.LocalDateTime;

public record FlightResponse(
        Long flightId,
        TripType tripType,
        String flightNumber,
        String locationFrom,
        String locationTo,
        int totalSeats,
        int flightDurationInMinutes,
        LocalDateTime departureTime,
        boolean hasDeparted
    ) {
}
