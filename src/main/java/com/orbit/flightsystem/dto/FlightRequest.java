package com.orbit.flightsystem.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class FlightRequest {

    @NotBlank(message = "is required")
    private String flightNumber;

    @NotBlank(message = "is required")
    private String origin;

    @NotBlank(message = "is required")
    @Size(min = 2, max = 4, message = "should be 2-4 letters")
    private String originCode;

    @NotBlank(message = "is required")
    private String destination;

    @NotBlank(message = "is required")
    @Size(min = 2, max = 4, message = "should be 2-4 letters")
    private String destinationCode;

    @NotNull(message = "is required")
    private LocalDateTime departureTime;

    @NotNull(message = "is required")
    private LocalDateTime arrivalTime;

    @NotBlank(message = "is required")
    private String gate;

    @NotBlank(message = "is required")
    private String aircraft;

    @Min(value = 1, message = "must be at least 1")
    private int totalSeats;

    @PositiveOrZero(message = "cannot be negative")
    private double price;

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getOriginCode() { return originCode; }
    public void setOriginCode(String originCode) { this.originCode = originCode; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDestinationCode() { return destinationCode; }
    public void setDestinationCode(String destinationCode) { this.destinationCode = destinationCode; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }

    public String getAircraft() { return aircraft; }
    public void setAircraft(String aircraft) { this.aircraft = aircraft; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
