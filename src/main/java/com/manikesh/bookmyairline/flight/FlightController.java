package com.manikesh.bookmyairline.flight;

import com.manikesh.bookmyairline.common.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/flights")
public class FlightController {
    public record CreateFlight(@NotBlank String flightNumber,
                               @NotBlank @Size(min = 3, max = 3) String origin,
                               @NotBlank @Size(min = 3, max = 3) String destination,
                               @NotNull Instant departureTime,
                               @NotNull Instant arrivalTime,
                               @NotNull @Positive BigDecimal price,
                               @Positive int seats) {}

    private final FlightRepository flights;

    public FlightController(FlightRepository flights) {
        this.flights = flights;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Flight create(@Valid @RequestBody CreateFlight r) {
        return flights.save(new Flight(r.flightNumber(), r.origin(), r.destination(),
                r.departureTime(), r.arrivalTime(), r.price(), r.seats()));
    }

    @GetMapping
    public List<Flight> search(@RequestParam("origin") String origin,
                               @RequestParam("destination") String destination,
                               @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {
        return flights.search(origin, destination, maxPrice);
    }

    @GetMapping("/{id}")
    public Flight get(@PathVariable("id") Long id) {
        return flights.findById(id).orElseThrow(() -> new NotFoundException("Flight not found"));
    }
}
