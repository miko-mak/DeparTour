package pl.mikomak.departour.mapper;

import org.springframework.stereotype.Component;
import pl.mikomak.departour.dto.PassengerRequest;
import pl.mikomak.departour.dto.PassengerResponse;
import pl.mikomak.departour.entity.Passenger;

@Component
public class PassengerMapper {

    public PassengerResponse mapToPassengerResponse(Passenger passenger) {
        return new PassengerResponse(
                passenger.getPassengerId(),
                passenger.getName(),
                passenger.getSurname(),
                passenger.getEmail(),
                passenger.getPhoneNumber()
        );
    }

    public Passenger mapToPassengerEntity(PassengerRequest passengerRequest) {
        Passenger passenger = new Passenger();
        passenger.setName(passengerRequest.name());
        passenger.setSurname(passengerRequest.surname());
        passenger.setEmail(passengerRequest.email());
        passenger.setPhoneNumber(passengerRequest.phoneNumber());
        return passenger;
    }

    public Passenger updatePassengerEntity(Passenger passenger, PassengerRequest passengerRequest) {
        passenger.setName(passengerRequest.name());
        passenger.setSurname(passengerRequest.surname());
        passenger.setEmail(passengerRequest.email());
        passenger.setPhoneNumber(passengerRequest.phoneNumber());
        return passenger;
    }

}
