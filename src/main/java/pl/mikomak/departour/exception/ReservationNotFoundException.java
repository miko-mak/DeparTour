package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import pl.mikomak.departour.exception.base.NotFoundException;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ReservationNotFoundException extends NotFoundException {

    public ReservationNotFoundException(String message) {
        super(message);
    }
}
