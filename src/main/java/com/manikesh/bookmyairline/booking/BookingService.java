package com.manikesh.bookmyairline.booking;

import com.manikesh.bookmyairline.common.NotFoundException;
import com.manikesh.bookmyairline.flight.Flight;
import com.manikesh.bookmyairline.flight.FlightRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final FlightRepository flights;
    private final BookingRepository bookings;
    private final ApplicationEventPublisher events;

    public BookingService(FlightRepository flights, BookingRepository bookings, ApplicationEventPublisher events) {
        this.flights = flights;
        this.bookings = bookings;
        this.events = events;
    }

    /** Lock, seat check, seat update and booking insert commit together or not at all. */
    @Transactional
    public Booking book(Long flightId, String userEmail, int seats) {
        Flight flight = flights.findByIdForUpdate(flightId)
                .orElseThrow(() -> new NotFoundException("Flight not found"));
        flight.reserve(seats);
        BigDecimal total = flight.getPrice().multiply(BigDecimal.valueOf(seats));
        Booking booking = bookings.save(new Booking(flightId, userEmail, seats, total));
        events.publishEvent(new BookingConfirmed(booking.getId(), flightId, userEmail, seats));
        return booking;
    }

    @Transactional(readOnly = true)
    public List<Booking> forUser(String userEmail) {
        return bookings.findByUserEmailOrderByCreatedAtDesc(userEmail);
    }
}
