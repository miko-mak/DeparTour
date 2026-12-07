package pl.mikomak.departour.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pl.mikomak.departour.dto.FlightRequest;
import pl.mikomak.departour.dto.FlightResponse;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.exception.FlightNotFoundException;
import pl.mikomak.departour.exception.InvalidFlightException;
import pl.mikomak.departour.mapper.FlightMapper;
import pl.mikomak.departour.repository.FlightRepository;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final FlightMapper flightMapper;

    public FlightService(FlightRepository flightRepository, FlightMapper flightMapper) {
        this.flightRepository = flightRepository;
        this.flightMapper = flightMapper;
    }

    @Transactional
    public FlightResponse createFlight(FlightRequest flightRequest) {
        this.validateFlight(flightRequest);

        Flight flight = this.flightMapper.mapToFlightEntity(flightRequest);
        Flight saved = this.flightRepository.save(flight);
        return this.flightMapper.mapToFlightResponse(saved);
    }

    @Transactional
    public void deleteFlight(Long flightId) {
        Flight flight = this.findFlightOrThrow(flightId);
        this.flightRepository.delete(flight);
    }

    @Transactional
    public void updateFlight(Long flightId, FlightRequest flightRequest) {
        Flight flightToUpdate = this.findFlightOrThrow(flightId);
        this.validateFlight(flightRequest);

        Flight updated = this.flightMapper.setupFlightAttributes(flightToUpdate, flightRequest);
        this.flightRepository.save(updated);
    }

    public FlightResponse getById(Long flightId) {
        return this.flightMapper.mapToFlightResponse(this.findFlightOrThrow(flightId));
    }

    public List<FlightResponse> getAll() {
        return this.flightRepository.findAll().stream()
                .map(this.flightMapper::mapToFlightResponse)
                .toList();
    }

    private Flight findFlightOrThrow(Long flightId) {
        return this.flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException("Flight with id " + flightId + " not found"));
    }

    private void validateFlight(FlightRequest flightRequest) {
        String locationFrom = flightRequest.locationFrom().trim();
        String locationTo = flightRequest.locationTo().trim();

        if (locationFrom.equalsIgnoreCase(locationTo)) {
            throw new InvalidFlightException("Location from and location to should be different");
        }
    }

}
