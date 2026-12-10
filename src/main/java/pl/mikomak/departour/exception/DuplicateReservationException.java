package pl.mikomak.departour.exception;

import pl.mikomak.departour.exception.base.ConflictException;

public class DuplicateReservationException extends ConflictException {

    public DuplicateReservationException(String message) {
        super(message);
    }
}
