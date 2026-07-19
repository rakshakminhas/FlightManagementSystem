package com.orbit.flightsystem.controller;

import com.orbit.flightsystem.dto.BookingRequest;
import com.orbit.flightsystem.model.Ticket;
import com.orbit.flightsystem.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketService.getAllTickets();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket bookTicket(@Valid @RequestBody BookingRequest request) {
        return ticketService.bookTicket(request);
    }

    @DeleteMapping("/{bookingCode}")
    public ResponseEntity<Void> cancelTicket(@PathVariable String bookingCode) {
        ticketService.cancelTicket(bookingCode);
        return ResponseEntity.noContent().build();
    }
}
