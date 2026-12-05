package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.*;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class SeatHoldService {

    private final BmsShowSeatRepository seats;
    private final HoldBookingRepository bookings;
    private final HoldingLineRepository lines;
    private final HoldClaimRepository claims;
    private final BmsCustomerRepository customers;

    public HoldTypes.View hold(long showId, HoldTypes.Input input){

        if(!customers.existsById(input.customerId())){
            throw new BmsMissing("Customer not found!");
        }

        long seatId = input.showSeatId();
        BmsShowSeat seat = seats.findForUpdate(showId, seatId)
                .orElseThrow(() -> new BmsMissing("Show seat not found!"));

        // CHECK FOR FUTURE SHOWS FOR GIVEN SHOW ID
        if(bookings.countFutureShows(showId) == 0){
            throw new BmsConflict("This show has started!");
        }

        long now = bookings.currentTimeMillis();
        claims.deleteExpired(seatId, now);

        if(claims.findForUpdate(seatId).isPresent()){
            throw new BmsConflict("Seat is already held or booked!");
        }

        int price = seat.getPriceRupees();
        long expiresAt = now + 300_000L;

        String ref = UUID.randomUUID().toString();

        bookings.saveAndFlush(new HoldBooking(ref, input.customerId(), showId, "HELD", expiresAt, now));
        lines.save(new HoldLine(new HoldLineId(ref, seatId), price));
        claims.save(new HoldClaim(seatId, ref, expiresAt));

        return new HoldTypes.View(ref, showId, seatId, price, expiresAt);
    }

}
