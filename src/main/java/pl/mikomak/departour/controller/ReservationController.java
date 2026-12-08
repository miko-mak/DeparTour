package pl.mikomak.departour.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.mikomak.departour.dto.*;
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

    @PostMapping(value = "/lookup")
    public ReservationResponse lookupReservation(@RequestBody @Valid ReservationLookupRequest reservationLookupRequest) {
        return this.reservationService.lookupReservation(reservationLookupRequest);
    }

    @PostMapping(value = "/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@RequestBody @Valid ReservationLookupRequest reservationLookupRequest) {
        this.reservationService.cancelReservation(reservationLookupRequest);
    }

    @PostMapping(value = "/seat")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeSeatOnReservation(@RequestBody @Valid SeatChangeRequest seatChangeRequest) {
        this.reservationService.changeSeat(seatChangeRequest);
    }

}
