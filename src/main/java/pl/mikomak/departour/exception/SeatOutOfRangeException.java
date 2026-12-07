package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SeatOutOfRangeException extends RuntimeException {

    public SeatOutOfRangeException(String message) {
        super(message);
    }
}
