package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class FlightAlreadyDepartedException extends RuntimeException {

    public FlightAlreadyDepartedException(String message) {
        super(message);
    }
}
