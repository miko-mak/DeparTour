package pl.mikomak.departour.service;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pl.mikomak.departour.dto.PassengerRequest;
import pl.mikomak.departour.dto.PassengerResponse;
import pl.mikomak.departour.entity.Passenger;
import pl.mikomak.departour.exception.EmailAlreadyExistsException;
import pl.mikomak.departour.exception.PassengerNotFoundException;
import pl.mikomak.departour.mapper.PassengerMapper;
import pl.mikomak.departour.repository.PassengerRepository;

import java.util.List;
import java.util.Locale;

@Service
public class PassengerService {

    private final static Logger log = LoggerFactory.getLogger(PassengerService.class);

    private final PassengerRepository passengerRepository;
    private final PassengerMapper passengerMapper;

    public PassengerService(PassengerRepository passengerRepository, PassengerMapper passengerMapper) {
        this.passengerRepository = passengerRepository;
        this.passengerMapper = passengerMapper;
    }

    @Transactional
    public PassengerResponse createPassenger(PassengerRequest passengerRequest) {
        String email = passengerRequest.email().toLowerCase(Locale.ROOT);
        if (this.passengerRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Provided email already exists in database");
        }

        Passenger passenger = this.passengerMapper.mapToPassengerEntity(passengerRequest);
        passenger.setEmail(email);

        Passenger saved = this.passengerRepository.save(passenger);
        log.info("Created passenger with id {}", saved.getPassengerId());
        return this.passengerMapper.mapToPassengerResponse(saved);
    }

    @Transactional
    public void deletePassenger(Long passengerId) {
        Passenger passenger = this.findPassengerOrThrow(passengerId);
        log.info("Trying to delete passenger with id {}", passenger.getPassengerId());
        this.passengerRepository.delete(passenger);
    }

    @Transactional
    public void updatePassenger(Long passengerId, PassengerRequest passengerRequest) {
        Passenger passengerToUpdate = this.findPassengerOrThrow(passengerId);
        String currentEmail = passengerToUpdate.getEmail();
        String newEmail = passengerRequest.email().toLowerCase(Locale.ROOT);

        if (!currentEmail.equals(newEmail) && this.passengerRepository.existsByEmail(newEmail)) {
            throw new EmailAlreadyExistsException("Provided email already exists in the database");
        }

        Passenger updated = this.passengerMapper.setupPassengerAttributes(passengerToUpdate, passengerRequest);
        updated.setEmail(newEmail);

        log.info("Updated passenger with id {}", updated.getPassengerId());
        this.passengerRepository.save(updated);
    }

    public PassengerResponse getById(Long passengerId) {
        return this.passengerMapper.mapToPassengerResponse(this.findPassengerOrThrow(passengerId));
    }

    public List<PassengerResponse> getAll() {
        return this.passengerRepository.findAll().stream()
                .map(this.passengerMapper::mapToPassengerResponse)
                .toList();
    }

    public Passenger findPassengerOrThrow(Long passengerId) {
        return this.passengerRepository.findById(passengerId)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger with id " + passengerId + " not found"));
    }

}
