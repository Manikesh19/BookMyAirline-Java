package com.manikesh.bookmyairline.booking;

import static org.assertj.core.api.Assertions.assertThat;

import com.manikesh.bookmyairline.common.ConflictException;
import com.manikesh.bookmyairline.flight.Flight;
import com.manikesh.bookmyairline.flight.FlightRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class ConcurrentBookingTest {
    @Autowired BookingService service;
    @Autowired FlightRepository flights;
    @Autowired BookingRepository bookings;
    @MockitoBean BookingEventPublisher publisher;

    @Test
    void neverSellsMoreSeatsThanTheFlightHas() throws Exception {
        Instant departure = Instant.parse("2027-02-01T06:00:00Z");
        Long flightId = flights.save(new Flight("AB202", "DEL", "BOM", departure,
                departure.plusSeconds(7200), new BigDecimal("4000.00"), 5)).getId();
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> attempts = new ArrayList<>();
        try {
            for (int i = 0; i < 20; i++) {
                String user = "user" + i + "@example.com";
                attempts.add(pool.submit(() -> {
                    start.await();
                    try {
                        service.book(flightId, user, 1);
                        return true;
                    } catch (ConflictException soldOut) {
                        return false;
                    }
                }));
            }
            start.countDown();
            int sold = 0;
            for (Future<Boolean> attempt : attempts) {
                if (attempt.get(30, TimeUnit.SECONDS)) {
                    sold++;
                }
            }
            assertThat(sold).isEqualTo(5);
            assertThat(bookings.count()).isEqualTo(5);
            assertThat(flights.findById(flightId).orElseThrow().getAvailableSeats()).isZero();
        } finally {
            pool.shutdownNow();
        }
    }
}
