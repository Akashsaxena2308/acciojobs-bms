package com.acciojobs.bookmyshow.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class HoldTypes {

    public record Input(@NotNull @Positive Long customerId,
                        @NotNull @Positive Long showSeatId){

    }

    public record View(String ref,
                       long showId,
                       long showSeatId,
                       int priceRupees,
                       long expiresAt){

    }

}
