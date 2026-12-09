package pl.mikomak.departour.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import pl.mikomak.departour.exception.base.BadRequestException;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SeatOutOfRangeException extends BadRequestException {

    public SeatOutOfRangeException(String message) {
        super(message);
    }
}
