package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsTheatreSeat;
import com.acciojobs.bookmyshow.enums.SeatTier;

public record LayoutSeatView(Long id,
                             String label,
                             SeatTier tier) {
    public static LayoutSeatView from(BmsTheatreSeat theatreSeat){
        return new LayoutSeatView(theatreSeat.getId(),
                theatreSeat.getLabel(), theatreSeat.getTier());
    }
}
