package pl.mikomak.departour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.mikomak.departour.dto.FlightRequest;
import pl.mikomak.departour.dto.FlightResponse;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.entity.TripType;
import pl.mikomak.departour.exception.FlightNotFoundException;
import pl.mikomak.departour.exception.InvalidFlightException;
import pl.mikomak.departour.mapper.FlightMapper;
import pl.mikomak.departour.repository.FlightRepository;
import pl.mikomak.departour.repository.ReservationRepository;
import pl.mikomak.departour.service.FlightService;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    FlightRepository flightRepository;

    @Mock
    FlightMapper flightMapper;

    @Mock
    ReservationRepository reservationRepository;

    @InjectMocks
    FlightService flightService;

    @Test
    void shouldCreateNewFlightIfCorrect() {
        FlightRequest flightRequest = new FlightRequest(
                TripType.ROUND_TRIP,
                "LO45",
                "Warszawa",
                "Ateny",
                300,
                120,
                LocalDateTime.now().plusDays(1)
        );

        FlightResponse expected = new FlightResponse(1L,
                TripType.ROUND_TRIP,
                "LO45",
                "Warszawa",
                "Ateny",
                300,
                120,
                LocalDateTime.now().plusDays(1),
                false
        );

        Flight flight = new Flight();
        when(this.flightMapper.mapToFlightEntity(flightRequest)).thenReturn(flight);
        when(this.flightRepository.save(flight)).thenReturn(flight);
        when(this.flightMapper.mapToFlightResponse(flight)).thenReturn(expected);

        FlightResponse result = this.flightService.createFlight(flightRequest);
        assertEquals(expected, result);
    }


    @Test
    void shouldReturnFlightWhenFound() {
        Flight flight = new Flight();
        when(this.flightRepository.findById(1L)).thenReturn(Optional.of(flight));

        FlightResponse expected = new FlightResponse(
                1L,
                TripType.ROUND_TRIP,
                "LO45",
                "Warszawa",
                "Ateny",
                300,
                120,
                LocalDateTime.now().plusDays(1),
                false
        );

        when(this.flightMapper.mapToFlightResponse(flight)).thenReturn(expected);

        FlightResponse result = this.flightService.getById(1L);
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowExceptionIfFlightNotFound() {
        Long flightId = 1L;
        when(this.flightRepository.findById(flightId)).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class, () -> {
            this.flightService.deleteFlight(flightId);
        });
    }

    @Test
    void shouldThrowExceptionIfLocationFromMatchLocationTo() {
        String locationFrom = "Warszawa";
        String locationTo = " WarSZawa ";

        FlightRequest flightRequest = new FlightRequest(
                TripType.ROUND_TRIP,
                "LO45",
                locationFrom,
                locationTo,
                300,
                120,
                LocalDateTime.now().plusDays(1)
        );

        assertThrows(InvalidFlightException.class, () -> {
            this.flightService.createFlight(flightRequest);
        });
    }

}
