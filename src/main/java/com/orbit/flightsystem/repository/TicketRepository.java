package com.orbit.flightsystem.repository;

import com.orbit.flightsystem.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByBookingCodeIgnoreCase(String bookingCode);

    List<Ticket> findByFlightId(Long flightId);
}
