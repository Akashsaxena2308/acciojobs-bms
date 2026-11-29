package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.LayoutSeatView;
import com.acciojobs.bookmyshow.service.LayoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/bms/theatres")
@RequiredArgsConstructor
public class LayoutApi {

    private final LayoutService service;

    @PostMapping("/{id}/layout")
    public List<LayoutSeatView> initialize(@PathVariable("id") long id){
        return service.initialize(id);
    }
}
