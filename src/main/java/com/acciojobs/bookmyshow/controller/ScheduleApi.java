package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bms/schedule")
@RequiredArgsConstructor
public class ScheduleApi {
    private final ScheduleService service;

    @PostMapping
    public ShowTypes.View schedule(@RequestBody ShowTypes.Input input){
        return service.schedule(input);
    }
}
// HTML -- Structure Document --> DOM

// CSS -- Style / Animations / Effects

// JS -- User interactions / Updates DOM tree / Dynamic effects
