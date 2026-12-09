package pl.mikomak.departour.exception;

import pl.mikomak.departour.exception.base.BadRequestException;

public class SeatAlreadyAssignedException extends BadRequestException {

    public SeatAlreadyAssignedException(String message) {
        super(message);
    }
}
