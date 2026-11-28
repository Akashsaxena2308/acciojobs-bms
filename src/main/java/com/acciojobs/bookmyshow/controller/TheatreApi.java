package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.TheatreTypes;
import com.acciojobs.bookmyshow.service.TheatreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bms/theatre")
@RequiredArgsConstructor
public class TheatreApi {
    private final TheatreService service;

    @PostMapping
    public TheatreTypes.View create(@Valid @RequestBody TheatreTypes.Input input) {
        return service.create(input);
    }

    @GetMapping("/{id}")
    public TheatreTypes.View get(@PathVariable("id") long id){
        return service.get(id);
    }

}
