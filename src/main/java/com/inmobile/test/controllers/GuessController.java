package com.inmobile.test.controllers;

import com.inmobile.test.dtos.UserDTO;
import com.inmobile.test.dtos.requests.GuessRequest;
import com.inmobile.test.dtos.requests.LoginRequest;
import com.inmobile.test.dtos.responses.ApiResponse;
import com.inmobile.test.dtos.responses.GuessResponse;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.services.GuessService;
import com.inmobile.test.services.impls.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class GuessController {

    private final GuessService guessService;
    private final UserService userService;

    @PostMapping("/guess")
    ApiResponse<GuessResponse> guess(@RequestBody @Valid GuessRequest request, @AuthenticationPrincipal Jwt jwt) throws Exception {
        var userId = jwt.getSubject();
        // var isHaveTurns = userService.isHaveTurns(Long.valueOf(userId));
        // if(!isHaveTurns){
        //     return new ApiResponse<GuessResponse> (HttpStatus.BAD_REQUEST.value(), "No Turn left, please buy new turns", null);
        // }
  
        var data = guessService.guess(request, Long.valueOf(userId));

        if(data.isWin()){
            return new ApiResponse<GuessResponse> (HttpStatus.OK.value(), "Congratulations! You guessed the number.", data);
        } else {
            return new ApiResponse<GuessResponse> (HttpStatus.BAD_REQUEST.value(), "Sorry, you didn't guess the number.", data);
        }   
    }
}
