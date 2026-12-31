package com.manikesh.bookmyairline.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    public record CreateBooking(@NotNull Long flightId, @Min(1) @Max(9) int seats) {}

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking book(@Valid @RequestBody CreateBooking body, Authentication user) {
        // The user comes from the verified token, never from the request body.
        return service.book(body.flightId(), user.getName(), body.seats());
    }

    @GetMapping
    public List<Booking> mine(Authentication user) {
        return service.forUser(user.getName());
    }
}
