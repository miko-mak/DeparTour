package pl.mikomak.departour.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import pl.mikomak.departour.event.PassengerSeatChangedEvent;
import pl.mikomak.departour.event.ReservationCancelledEvent;
import pl.mikomak.departour.event.ReservationCreatedEvent;
import pl.mikomak.departour.service.EmailSenderService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class EmailNotificationListener {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");

    private static final String RESERVATION_CREATED_TEMPLATE = """
            Dzień dobry,
            poniżej znajdują się informacje dotyczące rezerwacji:

            Numer lotu: {FLIGHT_NUMBER}
            Numer rezerwacji: {RESERVATION_CODE}
            Numer siedzenia: {PASSENGER_SEAT}
            Data wylotu: {DEPARTURE_TIME}
            """;

    private static final String RESERVATION_CANCELLED_TEMPLATE = """
            Dzień dobry,
            potwierdzamy anulowanie rezerwacji.

            Numer lotu: {FLIGHT_NUMBER}
            Data wylotu: {DEPARTURE_TIME}
            """;

    private static final String SEAT_CHANGED_TEMPLATE = """
            Dzień dobry,
            potwierdzamy zmianę miejsca w samolocie.

            Numer lotu: {FLIGHT_NUMBER}
            Poprzednie miejsce: {PREVIOUS_SEAT}
            Nowe miejsce: {NEW_SEAT}
            Data wylotu: {DEPARTURE_TIME}
            """;

    private final EmailSenderService emailSenderService;

    public EmailNotificationListener(EmailSenderService emailSenderService) {
        this.emailSenderService = emailSenderService;
    }

    @TransactionalEventListener
    public void handleReservationCreatedEvent(ReservationCreatedEvent event) {
        String subject = createSubject("Potwierdzenie lotu", event.locationFrom(), event.locationTo());

        String message = RESERVATION_CREATED_TEMPLATE
                .replace("{FLIGHT_NUMBER}", event.flightNumber())
                .replace("{RESERVATION_CODE}", event.reservationCode())
                .replace("{PASSENGER_SEAT}", event.passengerSeat())
                .replace("{DEPARTURE_TIME}", formatDate(event.departureTime()));

        this.emailSenderService.sendEmail(event.passengerEmail(), subject, message);
    }

    @TransactionalEventListener
    public void handleReservationCancelledEvent(ReservationCancelledEvent event) {
        String subject = createSubject("Anulowanie rezerwacji", event.locationFrom(), event.locationTo());

        String message = RESERVATION_CANCELLED_TEMPLATE
                .replace("{FLIGHT_NUMBER}", event.flightNumber())
                .replace("{DEPARTURE_TIME}", formatDate(event.departureTime()));

        this.emailSenderService.sendEmail(event.passengerEmail(), subject, message);
    }

    @TransactionalEventListener
    public void handlePassengerSeatChangedEvent(PassengerSeatChangedEvent event) {
        String subject = createSubject("Zmiana miejsca w rezerwacji", event.locationFrom(), event.locationTo());

        String message = SEAT_CHANGED_TEMPLATE
                .replace("{FLIGHT_NUMBER}", event.flightNumber())
                .replace("{PREVIOUS_SEAT}", event.previousSeat())
                .replace("{NEW_SEAT}", event.newSeat())
                .replace("{DEPARTURE_TIME}", formatDate(event.departureTime()));

        this.emailSenderService.sendEmail(event.passengerEmail(), subject, message);
    }

    private String createSubject(String prefix, String locationFrom, String locationTo) {
        return prefix + " " + locationFrom + " -> " + locationTo;
    }

    private String formatDate(LocalDateTime dateTime) {
        return dateTime.format(DATE_FORMATTER);
    }

}
