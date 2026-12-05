package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.HoldTypes;
import com.acciojobs.bookmyshow.service.SeatHoldService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bms/shows")
@RequiredArgsConstructor
public class SeatHoldApi {

    private final SeatHoldService service;

    @PostMapping("/{showId}/holds")
    public HoldTypes.View hold(@PathVariable("showId") long showId,
                             @Valid @RequestBody HoldTypes.Input input){
        return service.hold(showId, input);
    }
}
