package pl.mikomak.departour.exception;

import pl.mikomak.departour.exception.base.ConflictException;

public class FlightTimeConflictException extends ConflictException {

    public FlightTimeConflictException(String message) {
        super(message);
    }
}
