package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import com.acciojobs.bookmyshow.entity.HoldBooking;
import com.acciojobs.bookmyshow.entity.HoldClaim;
import com.acciojobs.bookmyshow.enums.SeatStatus;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowReadService {

    //SHOW READ SERVICE

    private final BmsMovieRepository movies;
    private final BmsShowRepository shows;
    private final BmsShowSeatRepository seatInventory;
    private final HoldClaimRepository claims;
    private final HoldBookingRepository bookings;

    // /bms/shows?movieId={movieId} --> When and Where a Show is available
    public List<ShowTypes.View> forMovie(long movieId){

        if(!movies.existsById(movieId)){
            throw new BmsMissing("Movie not found!");
        }

        List<ShowTypes.View> result = new ArrayList<>();
        for(BmsShow show :  shows.findByMovieIdOrderByStartsAtAscIdAsc(movieId)){
            result.add(ShowTypes.View.from(show));
        }

        return result;
    }

    // /bms/shows/{showId}/seat --> SEAT MAP --> Seat Availability and Seat Price
    // A1 A2 A3 A4 A5 A6 A7 A8  --> row 1
    // B1 B2 B3 B4 B5 B6 B7 B8 --> Row 2
    // C1 C2 C3 C4 C5 C6 C7 C8 --> Row 3
    // D1 D2 D3 D4 D5 D6 D7 D8 --> Row 4
    public ShowTypes.MapView seatMap(long showId){
        if(!shows.existsById(showId)){
            throw new BmsMissing("Show not available!");
        }

        List<BmsShowSeat> inventory = seatInventory.findByShowIdOrderByPhysicalSeatLabelAsc(showId);

        if(inventory.isEmpty()){
            return new ShowTypes.MapView(showId, 0, List.of());
        }

        List<Long> seatIds = inventory.stream().map(BmsShowSeat::getId).toList();

        Map<Long, HoldClaim> claimBySeat = new HashMap<>();

        for(HoldClaim claim :  claims.findBySeatIdIn(seatIds)){
            claimBySeat.put(claim.getSeatId(), claim);
        }

        long now = bookings.currentTimeMillis();
        long available = 0;
        List<ShowTypes.Seat> rows = new ArrayList<>();
        for(BmsShowSeat seat : inventory){
            SeatStatus status = seatStatus(claimBySeat.get(seat.getId()), now);
            if (status == SeatStatus.AVAILABLE) {
                available++;
            }
            rows.add(new ShowTypes.Seat(seat.getId(), seat.getPhysicalSeat().getId(), seat.getPhysicalSeat().getLabel(),
                    seat.getPhysicalSeat().getTier(), seat.getPriceRupees(), status));
        }

        return new ShowTypes.MapView(showId, available, rows);
    }

    private SeatStatus seatStatus(HoldClaim claim, long now){
        if(claim == null){
            return SeatStatus.AVAILABLE;
        }
        if(claim.getDeadline() == null){
            return SeatStatus.BOOKED;
        }
        return claim.getDeadline() > now ? SeatStatus.HELD : SeatStatus.AVAILABLE;
    }
}
