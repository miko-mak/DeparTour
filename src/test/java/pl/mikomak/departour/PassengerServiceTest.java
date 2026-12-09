package pl.mikomak.departour;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.mikomak.departour.dto.PassengerRequest;
import pl.mikomak.departour.dto.PassengerResponse;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.exception.EmailAlreadyExistsException;
import pl.mikomak.departour.exception.PassengerNotFoundException;
import pl.mikomak.departour.mapper.PassengerMapper;
import pl.mikomak.departour.repository.PassengerRepository;
import pl.mikomak.departour.service.PassengerService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerServiceTest {

    @Mock
    PassengerRepository passengerRepository;

    @Mock
    PassengerMapper passengerMapper = new PassengerMapper();

    @InjectMocks
    PassengerService passengerService;

    @Test
    void shouldCreatePassengerWhenEmailIsAvailable() {
        Passenger passenger = new Passenger();
        PassengerResponse expected = new PassengerResponse(
                1L, "Jan", "Niezbędny", "jan.niezbedny@gmail.com", "123456789");

        when(this.passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
        when(this.passengerMapper.mapToPassengerResponse(passenger)).thenReturn(expected);

        PassengerResponse result = passengerService.getById(1L);
        assertEquals(expected, result);
    }

    @Test
    void shouldAllowUpdateWithOwnEmail() {
        Passenger passenger = new Passenger();
        String email = "jan.niezbedny@gmail.com";
        passenger.setEmail(email);

        PassengerRequest passengerRequest = new PassengerRequest(
                "Janek", "Niezbędny", email, "123456789");

        when(this.passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
        when(this.passengerMapper.setupPassengerAttributes(passenger, passengerRequest)).thenReturn(passenger);

        this.passengerService.updatePassenger(1L, passengerRequest);

        verify(this.passengerRepository).save(passenger);
        verify(this.passengerRepository, never()).existsByEmail(email);
    }

    @Test
    void shouldRejectUpdateWithTakenEmail() {
        Passenger passenger = new Passenger();
        passenger.setEmail("jan.niezbedny@gmail.com");

        String newEmail = "baltazar.niezbedny@gmail.com";
        PassengerRequest passengerRequest = new PassengerRequest(
                "Baltazar", "Niezbędny", newEmail, "987654321");

        when(this.passengerRepository.findById(1L)).thenReturn(Optional.of(passenger));
        when(this.passengerRepository.existsByEmail(newEmail)).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> {
            this.passengerService.updatePassenger(1L, passengerRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfEmailNotAvailable() {
        String email = "jan.niezbedny@gmail.com";
        when(this.passengerRepository.existsByEmail(email)).thenReturn(true);

        PassengerRequest passengerRequest = new PassengerRequest(
                "Janek", "Niezbędny", email, "123456789");

        assertThrows(EmailAlreadyExistsException.class, () -> {
            this.passengerService.createPassenger(passengerRequest);
        });
    }

    @Test
    void shouldThrowExceptionIfPassengerNotFound() {
        when(this.passengerRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(PassengerNotFoundException.class, () -> {
            this.passengerService.getById(3L);
        });
    }

}
