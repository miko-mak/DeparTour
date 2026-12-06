package pl.mikomak.departour.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.mikomak.departour.dto.PassengerRequest;
import pl.mikomak.departour.dto.PassengerResponse;
import pl.mikomak.departour.service.PassengerService;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @GetMapping(value = "/{passengerId}")
    public PassengerResponse getPassenger(@PathVariable Long passengerId) {
        return this.passengerService.getById(passengerId);
    }

    @GetMapping
    public List<PassengerResponse> getAllPassengers() {
        return this.passengerService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PassengerResponse addPassenger(@RequestBody @Valid PassengerRequest passengerRequest) {
        return this.passengerService.createPassenger(passengerRequest);
    }

    @PutMapping("/{passengerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassenger(@PathVariable Long passengerId, @Valid @RequestBody PassengerRequest passengerRequest) {
        this.passengerService.updatePassenger(passengerId, passengerRequest);
    }

    @DeleteMapping("/{passengerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassenger(@PathVariable Long passengerId) {
        this.passengerService.deletePassenger(passengerId);
    }

}
