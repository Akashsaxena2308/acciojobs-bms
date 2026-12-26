package com.acciojobs.bookmyshow.model;

import java.util.List;

public record BookingConfirmed(String ref,
                               String email,
                               String movie,
                               String theatre,
                               String startsAt,
                               List<String> seats,
                               int totalRupees) {

    public static final String TOPIC = "bookmyshow-booking-confirmed-v1";
}
