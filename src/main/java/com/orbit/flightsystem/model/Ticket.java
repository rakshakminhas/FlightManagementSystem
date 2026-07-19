package com.orbit.flightsystem.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingCode;

    @Column(nullable = false)
    private Long flightId;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private String passengerName;

    @Column(nullable = false)
    private String passportId;

    @Column(nullable = false)
    private int seatsBooked;

    @Column(nullable = false)
    private double totalPrice;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime bookedAt;

    protected Ticket() {
        // required by JPA
    }

    public Ticket(String bookingCode, Long flightId, String flightNumber, String passengerName,
                  String passportId, int seatsBooked, double totalPrice) {
        this.bookingCode = bookingCode;
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.passengerName = passengerName;
        this.passportId = passportId;
        this.seatsBooked = seatsBooked;
        this.totalPrice = totalPrice;
        this.bookedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getBookingCode() { return bookingCode; }

    public Long getFlightId() { return flightId; }

    public String getFlightNumber() { return flightNumber; }

    public String getPassengerName() { return passengerName; }

    public String getPassportId() { return passportId; }

    public int getSeatsBooked() { return seatsBooked; }

    public double getTotalPrice() { return totalPrice; }

    public LocalDateTime getBookedAt() { return bookedAt; }
}
