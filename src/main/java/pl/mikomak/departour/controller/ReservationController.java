package pl.mikomak.departour.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.mikomak.departour.dto.ReservationRequest;
import pl.mikomak.departour.dto.ReservationResponse;
import pl.mikomak.departour.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(@RequestBody @Valid ReservationRequest reservationRequest) {
        return this.reservationService.createReservation(reservationRequest);
    }

}
