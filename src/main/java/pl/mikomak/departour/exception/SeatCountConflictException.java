package pl.mikomak.departour.exception;

import pl.mikomak.departour.exception.base.ConflictException;

public class SeatCountConflictException extends ConflictException {

    public SeatCountConflictException(String message) {
        super(message);
    }
}
