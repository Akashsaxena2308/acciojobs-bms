package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.ShowTypes;
import com.acciojobs.bookmyshow.service.ShowReadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bms/shows")
@RequiredArgsConstructor
public class ShowReadApi {
    private final ShowReadService service;

    @GetMapping
    public List<ShowTypes.View> forMovie(@RequestParam long movieId){
        return service.forMovie(movieId);
    }

    @GetMapping("/{id}/seat")
    public ShowTypes.MapView seatMap(@PathVariable("id") long id){
        return service.seatMap(id);
    }
}
