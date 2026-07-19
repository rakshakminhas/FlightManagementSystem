package com.orbit.flightsystem.service;

import com.orbit.flightsystem.dto.FlightRequest;
import com.orbit.flightsystem.exception.FlightNotFoundException;
import com.orbit.flightsystem.model.Flight;
import com.orbit.flightsystem.model.FlightStatus;
import com.orbit.flightsystem.repository.FlightRepository;
import com.orbit.flightsystem.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public FlightService(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlight(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException(id));
    }

    public Flight addFlight(FlightRequest request) {
        Flight flight = new Flight(
                request.getFlightNumber(),
                request.getOrigin(),
                request.getOriginCode().toUpperCase(),
                request.getDestination(),
                request.getDestinationCode().toUpperCase(),
                request.getDepartureTime(),
                request.getArrivalTime(),
                request.getGate(),
                request.getAircraft(),
                request.getTotalSeats(),
                request.getPrice()
        );
        return flightRepository.save(flight);
    }

    /** Deletes a flight and every ticket booked on it. */
    @Transactional
    public void deleteFlight(Long id) {
        Flight flight = getFlight(id);
        ticketRepository.deleteAll(ticketRepository.findByFlightId(flight.getId()));
        flightRepository.delete(flight);
    }

    @Transactional
    public Flight updateStatus(Long id, FlightStatus status) {
        Flight flight = getFlight(id);
        flight.setManualStatus(status);
        return flightRepository.save(flight);
    }
}
