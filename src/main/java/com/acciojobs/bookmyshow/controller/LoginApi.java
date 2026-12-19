package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.model.LoginTypes;
import com.acciojobs.bookmyshow.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bms/auth")
@RequiredArgsConstructor
public class LoginApi {

    private final LoginService service;

    @PostMapping("/login")
    public LoginTypes.Response login(@RequestBody LoginTypes.Request input){
        return service.login(input);
    }
}
