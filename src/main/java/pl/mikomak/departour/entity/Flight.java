package pl.mikomak.departour.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
public class Flight {

    private final static ZoneId ZONE_ID = ZoneId.of("Europe/Warsaw");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long flightId;

    @Enumerated(EnumType.STRING)
    private TripType tripType;

    private String flightNumber;
    private String locationFrom;
    private String locationTo;
    private int totalSeats;
    private int flightDurationInMinutes;
    private LocalDateTime departureTime;

    public Long getFlightId() {
        return this.flightId;
    }

    public String getFlightNumber() {
        return this.flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getLocationFrom() {
        return this.locationFrom;
    }

    public void setLocationFrom(String locationFrom) {
        this.locationFrom = locationFrom;
    }

    public String getLocationTo() {
        return this.locationTo;
    }

    public void setLocationTo(String locationTo) {
        this.locationTo = locationTo;
    }

    public int getTotalSeats() {
        return this.totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public int getFlightDurationInMinutes() {
        return this.flightDurationInMinutes;
    }

    public void setFlightDurationInMinutes(int flightDurationInMinutes) {
        this.flightDurationInMinutes = flightDurationInMinutes;
    }

    public TripType getTripType() {
        return this.tripType;
    }

    public void setTripType(TripType tripType) {
        this.tripType = tripType;
    }

    public LocalDateTime getDepartureTime() {
        return this.departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public boolean hasDeparted() {
        LocalDateTime now = LocalDateTime.now(ZONE_ID);
        return now.isAfter(getDepartureTime());
    }
}
