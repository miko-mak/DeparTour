package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PassengerNotFoundException extends RuntimeException {

    public PassengerNotFoundException(String errorMessage) {
        super(errorMessage);
    }
}
