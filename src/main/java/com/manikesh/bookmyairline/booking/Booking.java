package com.manikesh.bookmyairline.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long flightId;
    @Column(nullable = false)
    private String userEmail;
    @Column(nullable = false)
    private int seats;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Booking() {
    }

    public Booking(Long flightId, String userEmail, int seats, BigDecimal totalCost) {
        this.flightId = flightId;
        this.userEmail = userEmail;
        this.seats = seats;
        this.totalCost = totalCost;
    }

    public Long getId() { return id; }
    public Long getFlightId() { return flightId; }
    public String getUserEmail() { return userEmail; }
    public int getSeats() { return seats; }
    public BigDecimal getTotalCost() { return totalCost; }
    public Instant getCreatedAt() { return createdAt; }
}
