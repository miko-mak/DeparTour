package pl.mikomak.departour.util;

import pl.mikomak.departour.entity.Flight;

import java.time.LocalDateTime;

public final class FlightOverlapsUtil {

    public static boolean hasTimeConflict(Flight first, Flight second) {
        LocalDateTime departureFirst = first.getDepartureTime();
        LocalDateTime fullFirstFlightDuration = getFullFlightDuration(first, departureFirst);

        LocalDateTime departureSecond = second.getDepartureTime();
        LocalDateTime fullSecondFlightDuration = getFullFlightDuration(second, departureSecond);

        return departureFirst.isBefore(fullSecondFlightDuration) &&
               departureSecond.isBefore(fullFirstFlightDuration);
    }

    private static LocalDateTime getFullFlightDuration(Flight flight, LocalDateTime departureTime) {
        int flightDuration = flight.getFlightDurationInMinutes();
        return departureTime.plusMinutes(flightDuration);
    }

    private FlightOverlapsUtil() { }
}
