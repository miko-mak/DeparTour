package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import pl.mikomak.departour.exception.base.ConflictException;

@ResponseStatus(HttpStatus.CONFLICT)
public class SeatAlreadyReservedException extends ConflictException {

    public SeatAlreadyReservedException(String message) {
        super(message);
    }
}
