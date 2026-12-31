package com.manikesh.bookmyairline.booking;

public record BookingConfirmed(Long bookingId, Long flightId, String userEmail, int seats) {}
