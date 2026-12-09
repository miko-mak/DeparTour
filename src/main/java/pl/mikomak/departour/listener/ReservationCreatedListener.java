package pl.mikomak.departour.listener;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import pl.mikomak.departour.event.ReservationCreatedEvent;
import pl.mikomak.departour.service.EmailSenderService;

import java.time.format.DateTimeFormatter;

@Component
public class ReservationCreatedListener {

    private final EmailSenderService emailSenderService;

    public ReservationCreatedListener(EmailSenderService emailSenderService) {
        this.emailSenderService = emailSenderService;
    }

    @TransactionalEventListener
    public void handleReservationCreatedEvent(ReservationCreatedEvent reservationCreatedEvent) {
        String receiver = reservationCreatedEvent.passengerEmail();
        String reservationCode = reservationCreatedEvent.reservationCode();
        String flightNumber = reservationCreatedEvent.flightNumber();

        String locationFrom = reservationCreatedEvent.locationFrom();
        String locationTo = reservationCreatedEvent.locationTo();
        String passengerSeat = reservationCreatedEvent.passengerSeat();

        String departureTime = reservationCreatedEvent.departureTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm"));

        String subject = "Potwierdzenie lotu " + locationFrom + " -> " + locationTo;
        String message =
        """
        Dzień dobry,
        poniżej znajdują się informacje dotyczące rezerwacji:
        
        Numer lotu: {FLIGHT_NUMBER}
        Numer rezerwacji: {RESERVATION_CODE}
        Numer siedzenia: {PASSENGER_SEAT}
        Data wylotu: {DEPARTURE_TIME}
        """;

        message = message
                .replace("{FLIGHT_NUMBER}", flightNumber)
                .replace("{RESERVATION_CODE}", reservationCode)
                .replace("{PASSENGER_SEAT}", passengerSeat)
                .replace("{DEPARTURE_TIME}", departureTime);

        this.emailSenderService.sendEmail(receiver, subject, message);
    }

}
