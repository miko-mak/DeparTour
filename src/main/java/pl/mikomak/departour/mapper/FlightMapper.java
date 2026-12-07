package pl.mikomak.departour.mapper;

import org.springframework.stereotype.Component;
import pl.mikomak.departour.dto.FlightRequest;
import pl.mikomak.departour.dto.FlightResponse;
import pl.mikomak.departour.entity.Flight;

@Component
public class FlightMapper {

    public FlightResponse mapToFlightResponse(Flight flight) {
        return new FlightResponse(
                flight.getFlightId(),
                flight.getTripType(),
                flight.getFlightNumber(),
                flight.getLocationFrom(),
                flight.getLocationTo(),
                flight.getTotalSeats(),
                flight.getFlightDurationInMinutes(),
                flight.getDepartureTime(),
                flight.hasDeparted()
        );
    }

    public Flight setupFlightAttributes(Flight flight, FlightRequest flightRequest) {
        flight.setTripType(flightRequest.tripType());
        flight.setFlightNumber(flightRequest.flightNumber());
        flight.setLocationFrom(flightRequest.locationFrom());
        flight.setLocationTo(flightRequest.locationTo());
        flight.setTotalSeats(flightRequest.totalSeats());
        flight.setFlightDurationInMinutes(flightRequest.flightDurationInMinutes());
        flight.setDepartureTime(flightRequest.departureTime());
        return flight;
    }

    public Flight mapToFlightEntity(FlightRequest flightRequest) {
        Flight flight = new Flight();
        return this.setupFlightAttributes(flight, flightRequest);
    }

}
