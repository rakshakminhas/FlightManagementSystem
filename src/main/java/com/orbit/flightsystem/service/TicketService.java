package com.orbit.flightsystem.service;

import com.orbit.flightsystem.dto.BookingRequest;
import com.orbit.flightsystem.exception.SeatUnavailableException;
import com.orbit.flightsystem.exception.TicketNotFoundException;
import com.orbit.flightsystem.model.Flight;
import com.orbit.flightsystem.model.Ticket;
import com.orbit.flightsystem.repository.FlightRepository;
import com.orbit.flightsystem.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
public class TicketService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;
    private final FlightService flightService;

    public TicketService(TicketRepository ticketRepository, FlightRepository flightRepository,
                          FlightService flightService) {
        this.ticketRepository = ticketRepository;
        this.flightRepository = flightRepository;
        this.flightService = flightService;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @Transactional
    public Ticket bookTicket(BookingRequest request) {
        Flight flight = flightService.getFlight(request.getFlightId());

        if (!flight.reserveSeats(request.getSeats())) {
            throw new SeatUnavailableException(
                    "Only " + flight.getAvailableSeats() + " seat(s) left on flight " + flight.getFlightNumber());
        }
        flightRepository.save(flight);

        String code = generateBookingCode();
        double total = request.getSeats() * flight.getPrice();
        Ticket ticket = new Ticket(code, flight.getId(), flight.getFlightNumber(),
                request.getPassengerName(), request.getPassportId(), request.getSeats(), total);
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(String bookingCode) {
        Ticket ticket = ticketRepository.findByBookingCodeIgnoreCase(bookingCode)
                .orElseThrow(() -> new TicketNotFoundException(bookingCode));

        flightRepository.findById(ticket.getFlightId()).ifPresent(flight -> {
            flight.releaseSeats(ticket.getSeatsBooked());
            flightRepository.save(flight);
        });
        ticketRepository.delete(ticket);
    }

    private String generateBookingCode() {
        StringBuilder sb = new StringBuilder("OR-");
        for (int i = 0; i < 5; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
