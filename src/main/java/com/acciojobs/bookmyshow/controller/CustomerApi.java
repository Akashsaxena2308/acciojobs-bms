package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.CustomerTypes;
import com.acciojobs.bookmyshow.service.BmsCustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bms/customer")
@RequiredArgsConstructor
public class CustomerApi {

    private final BmsCustomerService service;

    @PostMapping
    public CustomerTypes.View create(@Valid @RequestBody CustomerTypes.Input input){
        return service.create(input);
    }

    @GetMapping("/{id}")
    public CustomerTypes.View get(@PathVariable("id") long id){
        return service.get(id);
    }

}

