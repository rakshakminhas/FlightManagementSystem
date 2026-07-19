package com.orbit.flightsystem.config;

import com.orbit.flightsystem.dto.BookingRequest;
import com.orbit.flightsystem.dto.FlightRequest;
import com.orbit.flightsystem.model.Flight;
import com.orbit.flightsystem.model.FlightStatus;
import com.orbit.flightsystem.repository.FlightRepository;
import com.orbit.flightsystem.service.FlightService;
import com.orbit.flightsystem.service.TicketService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final FlightRepository flightRepository;
    private final FlightService flightService;
    private final TicketService ticketService;

    public DataSeeder(FlightRepository flightRepository, FlightService flightService, TicketService ticketService) {
        this.flightRepository = flightRepository;
        this.flightService = flightService;
        this.ticketService = ticketService;
    }

    @Override
    public void run(String... args) {
        if (flightRepository.count() > 0) {
            return; // already seeded (e.g. app restarted against a persistent DB)
        }

        LocalDateTime now = LocalDateTime.now();

        Flight f1 = flightService.addFlight(flightRequest("OR 101", "Delhi", "DEL", "Singapore", "SIN",
                now.plusHours(2), now.plusHours(8), "B14", "A350", 220, 410));
        Flight f2 = flightService.addFlight(flightRequest("OR 204", "Mumbai", "BOM", "London", "LHR",
                now.minusHours(1), now.plusHours(8), "C02", "B777", 280, 720));
        flightService.addFlight(flightRequest("OR 318", "Delhi", "DEL", "Dubai", "DXB",
                now.plusHours(5), now.plusHours(9), "A22", "A320neo", 180, 190));
        Flight f4 = flightService.addFlight(flightRequest("OR 452", "Bengaluru", "BLR", "Tokyo", "HND",
                now.minusHours(10), now.minusHours(1), "D07", "B787", 240, 560));
        Flight f5 = flightService.addFlight(flightRequest("OR 519", "Delhi", "DEL", "New York", "JFK",
                now.plusHours(1), now.plusHours(15), "B03", "A350", 260, 890));

        // simulate background occupancy so the board doesn't look empty
        ticketService.bookTicket(bookingRequest(f1.getId(), "Asha Mehta", "P1102938", 174));
        ticketService.bookTicket(bookingRequest(f2.getId(), "Daniel Cho", "P8834211", 260));
        ticketService.bookTicket(bookingRequest(f4.getId(), "Priya Nair", "P4423190", 240));
        ticketService.bookTicket(bookingRequest(f5.getId(), "Marcus Ale", "P7712045", 110));

        flightService.updateStatus(f5.getId(), FlightStatus.DELAYED);
    }

    private FlightRequest flightRequest(String flightNumber, String origin, String originCode,
                                         String destination, String destinationCode,
                                         LocalDateTime departureTime, LocalDateTime arrivalTime,
                                         String gate, String aircraft, int totalSeats, double price) {
        FlightRequest request = new FlightRequest();
        request.setFlightNumber(flightNumber);
        request.setOrigin(origin);
        request.setOriginCode(originCode);
        request.setDestination(destination);
        request.setDestinationCode(destinationCode);
        request.setDepartureTime(departureTime);
        request.setArrivalTime(arrivalTime);
        request.setGate(gate);
        request.setAircraft(aircraft);
        request.setTotalSeats(totalSeats);
        request.setPrice(price);
        return request;
    }

    private BookingRequest bookingRequest(Long flightId, String name, String passport, int seats) {
        BookingRequest request = new BookingRequest();
        request.setFlightId(flightId);
        request.setPassengerName(name);
        request.setPassportId(passport);
        request.setSeats(seats);
        return request;
    }
}
