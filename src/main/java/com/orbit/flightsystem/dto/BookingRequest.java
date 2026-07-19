package com.orbit.flightsystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    @NotNull(message = "is required")
    private Long flightId;

    @NotBlank(message = "is required")
    private String passengerName;

    @NotBlank(message = "is required")
    private String passportId;

    @Min(value = 1, message = "must be at least 1")
    private int seats;

    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getPassportId() { return passportId; }
    public void setPassportId(String passportId) { this.passportId = passportId; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
}
