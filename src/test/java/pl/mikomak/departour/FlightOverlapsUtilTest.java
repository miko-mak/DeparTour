package pl.mikomak.departour;

import org.junit.jupiter.api.Test;
import pl.mikomak.departour.entity.Flight;
import pl.mikomak.departour.util.FlightOverlapsUtil;

import java.time.LocalDateTime;

public class FlightOverlapsUtilTest {

    @Test
    void shouldDetectConflictWhenFlightsDepartAtSameTime() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusMinutes(10));
        first.setFlightDurationInMinutes(50);

        Flight second = new Flight();
        second.setDepartureTime(now.plusMinutes(10));
        second.setFlightDurationInMinutes(30);

        assert (FlightOverlapsUtil.hasTimeConflict(first, second));
    }

    @Test
    void shouldDetectConflictWhenSecondDepartsDuringFirst() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusMinutes(10));
        first.setFlightDurationInMinutes(60);

        Flight second = new Flight();
        second.setDepartureTime(now.plusMinutes(40));
        second.setFlightDurationInMinutes(60);

        assert (FlightOverlapsUtil.hasTimeConflict(first, second));
    }

    @Test
    void shouldDetectConflictWhenSecondDepartsBeforeAndLandsDuringFirst() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusHours(3));
        first.setFlightDurationInMinutes(120);

        Flight second = new Flight();
        second.setDepartureTime(now.plusHours(1));
        second.setFlightDurationInMinutes(180);

        assert (FlightOverlapsUtil.hasTimeConflict(first, second));
    }

    @Test
    void shouldDetectConflictWhenSecondIsWithinFirst() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusMinutes(10));
        first.setFlightDurationInMinutes(600);

        Flight second = new Flight();
        second.setDepartureTime(now.plusHours(2));
        second.setFlightDurationInMinutes(60);

        assert (FlightOverlapsUtil.hasTimeConflict(first, second));
    }

    @Test
    void shouldNotDetectConflictWhenSecondDepartsExactlyAtLanding() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusMinutes(10));
        first.setFlightDurationInMinutes(120);

        Flight second = new Flight();
        second.setDepartureTime(now.plusMinutes(130));
        second.setFlightDurationInMinutes(60);

        assert (!FlightOverlapsUtil.hasTimeConflict(first, second));
    }

    @Test
    void shouldNotDetectConflictWhenFlightsAreOnDifferentDays() {
        LocalDateTime now = LocalDateTime.now();

        Flight first = new Flight();
        first.setDepartureTime(now.plusMinutes(10));
        first.setFlightDurationInMinutes(120);

        Flight second = new Flight();
        second.setDepartureTime(now.plusDays(1));
        second.setFlightDurationInMinutes(120);

        assert (!FlightOverlapsUtil.hasTimeConflict(first, second));
    }

}
