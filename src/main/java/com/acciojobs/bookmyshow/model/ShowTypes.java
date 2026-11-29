package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.enums.SeatStatus;
import com.acciojobs.bookmyshow.enums.SeatTier;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;

public class ShowTypes {

    public record Input(@NotNull @Positive Long movieId,
                        @NotNull Long theatreId,
                        @NotNull @Future LocalDateTime startsAt,
                        @NotNull @Positive Integer standardPrice,
                        @NotNull @Positive Integer premiumPrice){

    }

    public record View(Long id, Long movieId, String movie, Long theatreId,
                       String theatre, LocalDateTime startAt){
        public static View from(BmsShow show){
            return new View(show.getId(), show.getMovie().getId(), show.getMovie().getTitle(),
                    show.getTheatre().getId(), show.getTheatre().getName(), show.getStartsAt());
        }
    }

    public record Seat(Long showSeatId, Long physicalSeatId, String label, SeatTier tier, int priceRupees, SeatStatus status){

    }

    public record MapView(long showId, long availableCount, List<Seat> seats){

    }


}
