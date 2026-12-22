package com.volna.support.exception;

public class TicketDeletionNotAllowedException extends RuntimeException {

    public TicketDeletionNotAllowedException(String message) {
        super(message);
    }
}