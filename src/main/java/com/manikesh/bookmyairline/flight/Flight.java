package com.manikesh.bookmyairline.flight;

import com.manikesh.bookmyairline.common.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "flights", indexes = @Index(columnList = "origin, destination, departureTime"))
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String flightNumber;
    @Column(nullable = false, length = 3)
    private String origin;
    @Column(nullable = false, length = 3)
    private String destination;
    @Column(nullable = false)
    private Instant departureTime;
    @Column(nullable = false)
    private Instant arrivalTime;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Column(nullable = false)
    private int availableSeats;

    protected Flight() {
    }

    public Flight(String flightNumber, String origin, String destination,
                  Instant departureTime, Instant arrivalTime, BigDecimal price, int availableSeats) {
        if (!arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException("Arrival time must be after departure time");
        }
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.availableSeats = availableSeats;
    }

    /** Call only while holding the row lock taken by FlightRepository.findByIdForUpdate. */
    public void reserve(int seats) {
        if (seats < 1) {
            throw new IllegalArgumentException("At least one seat is required");
        }
        if (seats > availableSeats) {
            throw new ConflictException("Only " + availableSeats + " seats left");
        }
        availableSeats -= seats;
    }

    public Long getId() { return id; }
    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public Instant getDepartureTime() { return departureTime; }
    public Instant getArrivalTime() { return arrivalTime; }
    public BigDecimal getPrice() { return price; }
    public int getAvailableSeats() { return availableSeats; }
}
