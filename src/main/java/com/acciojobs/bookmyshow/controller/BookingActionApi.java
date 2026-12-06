package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.service.SeatHoldService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bms/bookings")
@RequiredArgsConstructor
public class BookingActionApi {

    private final SeatHoldService service;

//    @PostMapping("/{ref}/confirm")
//    public HoldTypes.BookingActionView confirm(@PathVariable("ref") String ref,
//                                              @Valid @RequestBody HoldTypes.BookingActionInput input){
//        return service.confirm(ref, input.customerId());
//    }

    @PostMapping("/{ref}/cancel")
    public HoldTypes.CancellationView cancel(@PathVariable("ref") String ref,
                                               @Valid @RequestBody HoldTypes.BookingActionInput input){
        return service.cancel(ref, input.customerId());
    }

    @GetMapping
    public List<HoldTypes.BookingListItem> listBookings(@RequestParam long customerId){
        return service.listBookings(customerId);
    }

    @GetMapping("/{ref}")
    public HoldTypes.BookingView details(@PathVariable("ref") String ref,
                                         @RequestParam long customerId){
        return service.details(ref, customerId);
    }

}
