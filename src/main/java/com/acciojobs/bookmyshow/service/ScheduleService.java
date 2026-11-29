package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.*;
import com.acciojobs.bookmyshow.enums.SeatStatus;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {
    private final BmsMovieRepository movies;
    private final BmsTheatreRepository theatres;
    private final BmsTheatreSeatRepository layout;
    private final BmsShowRepository shows;
    private final BmsShowSeatRepository seatInventory;

    public ShowTypes.View schedule(ShowTypes.Input input){

        // GET MOVIE DETAILS
        BmsMovie movie = movies.findById(input.movieId())
                .orElseThrow(() -> new BmsMissing("Movie not found!"));

        //GET THEATRE DETAILS
        BmsTheatre theatre = theatres.findById(input.theatreId())
                .orElseThrow(() -> new BmsMissing("Theatre not found!"));

        // VALIDATIONS --> START TIME
        // 10:00 , 14:00, 18:00 --> SLOTS --> MOVIE SHOW
        LocalTime start  = input.startsAt().toLocalTime();
        if(!List.of(LocalTime.of(10,0),
                LocalTime.of(14,0),
                LocalTime.of(18,0)).contains(start)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a supported start time!");
        }

        //GET A SEAT LAYOUT FOR SPECIFIC THEATRE
        List<BmsTheatreSeat> seats = layout.findByTheatreIdOrderByLabelAsc(input.theatreId());
        if(seats.isEmpty()){
            throw new BmsConflict("Initialize the Theatre seats first!");
        }


        //CREATE A SHOW
        BmsShow show = shows.save(new BmsShow(movie, theatre, input.startsAt()));

        for(BmsTheatreSeat seat : seats){
            int price = seat.getTier() == SeatTier.STANDARD ? input.standardPrice() : input.premiumPrice();

            seatInventory.save(new BmsShowSeat(show, seat, price, SeatStatus.AVAILABLE));
        }

        return ShowTypes.View.from(show);
    }
}

