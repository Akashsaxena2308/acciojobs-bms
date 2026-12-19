package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.service.SeatHoldService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bms/bookings")
@RequiredArgsConstructor
public class BookingActionApi {

    private final SeatHoldService service;

    @PostMapping("/{ref}/confirm")
    public HoldTypes.BookingActionView confirm(@PathVariable("ref") String ref,
                                               @AuthenticationPrincipal Jwt user){
        return service.confirm(ref, Long.parseLong(user.getSubject()));
    }

    @PostMapping("/{ref}/cancel")
    public HoldTypes.CancellationView cancel(@PathVariable("ref") String ref,
                                             @AuthenticationPrincipal Jwt user){
        return service.cancel(ref,  Long.parseLong(user.getSubject()));
    }

    @GetMapping
    public List<HoldTypes.BookingListItem> listBookings(@AuthenticationPrincipal Jwt user){
        return service.listBookings(Long.parseLong(user.getSubject()));
    }

    @GetMapping("/{ref}")
    public HoldTypes.BookingView details(@PathVariable("ref") String ref,
                                         @AuthenticationPrincipal Jwt user){
        return service.details(ref, Long.parseLong(user.getSubject()));
    }

}
