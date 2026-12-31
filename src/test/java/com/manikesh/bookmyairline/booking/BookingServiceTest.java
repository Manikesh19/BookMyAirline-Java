package com.manikesh.bookmyairline.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.manikesh.bookmyairline.common.ConflictException;
import com.manikesh.bookmyairline.common.NotFoundException;
import com.manikesh.bookmyairline.flight.Flight;
import com.manikesh.bookmyairline.flight.FlightRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock FlightRepository flights;
    @Mock BookingRepository bookings;
    @Mock ApplicationEventPublisher events;
    @InjectMocks BookingService service;

    private static Flight flightWithSeats(int seats) {
        Instant departure = Instant.parse("2027-02-01T06:00:00Z");
        return new Flight("AB101", "DEL", "BLR", departure, departure.plusSeconds(9000),
                new BigDecimal("4500.00"), seats);
    }

    @Test
    void booksSeatsAndCalculatesTotal() {
        Flight flight = flightWithSeats(5);
        when(flights.findByIdForUpdate(1L)).thenReturn(Optional.of(flight));
        when(bookings.save(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        Booking booking = service.book(1L, "a@example.com", 2);

        assertThat(booking.getTotalCost()).isEqualByComparingTo("9000.00");
        assertThat(flight.getAvailableSeats()).isEqualTo(3);
        verify(events).publishEvent(any(BookingConfirmed.class));
    }

    @Test
    void rejectsBookingWhenSeatsRunOut() {
        when(flights.findByIdForUpdate(1L)).thenReturn(Optional.of(flightWithSeats(1)));

        assertThatThrownBy(() -> service.book(1L, "a@example.com", 2)).isInstanceOf(ConflictException.class);

        verify(bookings, never()).save(any());
        verify(events, never()).publishEvent(any(BookingConfirmed.class));
    }

    @Test
    void rejectsUnknownFlight() {
        when(flights.findByIdForUpdate(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.book(9L, "a@example.com", 1)).isInstanceOf(NotFoundException.class);
    }
}
