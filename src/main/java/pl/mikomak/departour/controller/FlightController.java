package pl.mikomak.departour.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.mikomak.departour.dto.FlightRequest;
import pl.mikomak.departour.dto.FlightResponse;
import pl.mikomak.departour.service.FlightService;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping(value = "/{flightId}")
    public FlightResponse getFlight(@PathVariable Long flightId) {
        return this.flightService.getById(flightId);
    }

    @GetMapping
    public List<FlightResponse> getAllFlights() {
        return this.flightService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlightResponse addFlight(@RequestBody @Valid FlightRequest flightRequest) {
        return this.flightService.createFlight(flightRequest);
    }

    @PutMapping(value = "/{flightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateFlight(@PathVariable Long flightId, @Valid @RequestBody FlightRequest flightRequest) {
        this.flightService.updateFlight(flightId, flightRequest);
    }

    @DeleteMapping("/{flightId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlight(@PathVariable Long flightId) {
        this.flightService.deleteFlight(flightId);
    }

}
