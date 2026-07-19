package com.orbit.flightsystem.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "flights")
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private String origin;

    @Column(nullable = false, length = 3)
    private String originCode;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false, length = 3)
    private String destinationCode;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime departureTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Column(nullable = false)
    private String gate;

    @Column(nullable = false)
    private String aircraft;

    @Column(nullable = false)
    private int totalSeats;

    @Column(nullable = false)
    private int bookedSeats = 0;

    @Column(nullable = false)
    private double price;

    /** Manual override for DELAYED / CANCELLED. Null means "derive status from time". */
    @Enumerated(EnumType.STRING)
    private FlightStatus manualStatus;

    protected Flight() {
        // required by JPA
    }

    public Flight(String flightNumber, String origin, String originCode, String destination,
                  String destinationCode, LocalDateTime departureTime, LocalDateTime arrivalTime,
                  String gate, String aircraft, int totalSeats, double price) {
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.originCode = originCode;
        this.destination = destination;
        this.destinationCode = destinationCode;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.gate = gate;
        this.aircraft = aircraft;
        this.totalSeats = totalSeats;
        this.bookedSeats = 0;
        this.price = price;
    }

    // ---------------- computed / derived (not persisted columns) ----------------

    /** Live status derived from current time, unless manually overridden by ops. */
    public FlightStatus getStatus() {
        if (manualStatus == FlightStatus.CANCELLED || manualStatus == FlightStatus.DELAYED) {
            return manualStatus;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(departureTime.minusMinutes(45))) return FlightStatus.SCHEDULED;
        if (now.isBefore(departureTime)) return FlightStatus.BOARDING;
        if (now.isBefore(arrivalTime)) return FlightStatus.IN_AIR;
        return FlightStatus.LANDED;
    }

    /** Percentage of the journey completed, 0-100, based on current time. */
    public int getProgressPercent() {
        LocalDateTime now = LocalDateTime.now();
        if (!now.isAfter(departureTime)) return 0;
        if (!now.isBefore(arrivalTime)) return 100;
        long total = Duration.between(departureTime, arrivalTime).toMillis();
        long elapsed = Duration.between(departureTime, now).toMillis();
        if (total <= 0) return 100;
        return (int) Math.round((elapsed * 100.0) / total);
    }

    public int getAvailableSeats() {
        return totalSeats - bookedSeats;
    }

    // ---------------- seat mutation helpers (called from service layer) ----------------

    public boolean reserveSeats(int count) {
        if (count <= 0 || count > getAvailableSeats()) return false;
        bookedSeats += count;
        return true;
    }

    public void releaseSeats(int count) {
        bookedSeats = Math.max(0, bookedSeats - count);
    }

    // ---------------- getters / setters ----------------

    public Long getId() { return id; }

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

    public int getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(int bookedSeats) { this.bookedSeats = bookedSeats; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public FlightStatus getManualStatus() { return manualStatus; }
    public void setManualStatus(FlightStatus manualStatus) { this.manualStatus = manualStatus; }
}
