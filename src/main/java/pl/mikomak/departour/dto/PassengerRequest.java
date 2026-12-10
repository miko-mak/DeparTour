package pl.mikomak.departour.dto;

import jakarta.validation.constraints.*;

public record PassengerRequest(
        @NotBlank @Size(max = 60)
        String name,

        @NotBlank @Size(max = 60)
        String surname,

        @NotBlank @Email @Size(max = 255)
        String email,

        @NotBlank
        @Pattern(regexp = "^\\+?[1-9]\\d{8,14}$", message = "invalid phone number format")
        String phoneNumber
    ) {
}