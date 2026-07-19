package com.orbit.flightsystem.controller;

import com.orbit.flightsystem.dto.FlightRequest;
import com.orbit.flightsystem.model.Flight;
import com.orbit.flightsystem.model.FlightStatus;
import com.orbit.flightsystem.service.FlightService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public List<Flight> getAllFlights() {
        return flightService.getAllFlights();
    }

    @GetMapping("/{id}")
    public Flight getFlight(@PathVariable Long id) {
        return flightService.getFlight(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Flight addFlight(@Valid @RequestBody FlightRequest request) {
        return flightService.addFlight(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public Flight updateStatus(@PathVariable Long id, @RequestParam FlightStatus status) {
        return flightService.updateStatus(id, status);
    }
}
