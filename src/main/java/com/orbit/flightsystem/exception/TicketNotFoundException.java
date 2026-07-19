package com.orbit.flightsystem.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String bookingCode) {
        super("No booking found with code " + bookingCode);
    }
}
