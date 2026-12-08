package pl.mikomak.departour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReservationLookupRequest(
        @NotBlank
        @Size(max=10)
        String reservationCode,

        @NotBlank @Size(max=60)
        String passengerSurname
    ) {
}
