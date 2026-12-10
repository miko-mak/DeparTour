package pl.mikomak.departour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReservationRequest(
        @NotNull
        Long passengerId,

        @NotNull
        Long flightId,

        @NotBlank
        @Pattern(regexp = "^[1-9][0-9]{0,2}[A-Fa-f]$", message = "invalid seat format (example: 10F)")
        String passengerSeat
    ) {
}