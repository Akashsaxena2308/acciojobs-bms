package com.acciojobs.bookmyshow.controller;

import com.acciojobs.bookmyshow.support.CinemaChatFlow;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CinemaChatApi {

    private final CinemaChatFlow flow;

    public record Question(@NotBlank @Size(max = 500) String question,
                           List<CinemaChatFlow.Turn> history){};

    @PostMapping("/bms/chat")
    public CinemaChatFlow.Response chat(@RequestBody Question input, @AuthenticationPrincipal Jwt user){
        List<CinemaChatFlow.Turn> history = input.history() == null ? List.of() : input.history();

        return flow.ask(input.question(), history, Long.parseLong(user.getSubject()));
    }
}
