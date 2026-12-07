package pl.mikomak.departour.dto;

import jakarta.validation.constraints.*;
import pl.mikomak.departour.entity.TripType;

import java.time.LocalDateTime;

public record FlightRequest(
        @NotNull
        TripType tripType,

        @NotBlank @Size(max = 20)
        String flightNumber,

        @NotBlank @Size(max = 100)
        String locationFrom,

        @NotBlank @Size(max = 100)
        String locationTo,

        @Positive
        int totalSeats,

        @Positive
        int flightDurationInMinutes,

        @NotNull @Future
        LocalDateTime departureTime
    ) {
}
