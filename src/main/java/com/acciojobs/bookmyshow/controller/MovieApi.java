package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.MovieTypes;
import com.acciojobs.bookmyshow.service.BmsMovieCacheService;
import com.acciojobs.bookmyshow.service.BmsMovieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bms/movies")
@RequiredArgsConstructor
public class MovieApi {

    private final BmsMovieService service;
    private final BmsMovieCacheService cacheService;

    @PostMapping
    public MovieTypes.View create(@Valid @RequestBody MovieTypes.Input input){
        return service.create(input);
    }

    @GetMapping("/{id}")
    public MovieTypes.View get(@PathVariable("id") long id){
        return service.get(id);
    }

    @GetMapping
    public List<MovieTypes.View> list(){
        return service.list();
    }
}
