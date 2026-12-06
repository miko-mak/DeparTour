package pl.mikomak.departour.dto;

public record PassengerResponse(
        Long passengerId,
        String name,
        String surname,
        String email,
        String phoneNumber
    ) {
}
