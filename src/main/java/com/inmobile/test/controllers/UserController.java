package com.inmobile.test.controllers;

import com.inmobile.test.dtos.LeaderboardEntryDTO;
import com.inmobile.test.dtos.UserDTO;
import com.inmobile.test.dtos.requests.LoginRequest;
import com.inmobile.test.dtos.responses.ApiResponse;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.services.impls.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    ApiResponse<UserDTO> me(@AuthenticationPrincipal Jwt jwt) throws Exception {
        var userId = jwt.getSubject();
        var data = userService.me(Long.valueOf(userId));
        return new ApiResponse<UserDTO> (HttpStatus.OK.value(), "success", data);
    }

    @GetMapping("/leaderboard")
    ApiResponse<List<LeaderboardEntryDTO>>  leaderboard(){
        var data = userService.leaderboard();
        return new ApiResponse<List<LeaderboardEntryDTO>> (HttpStatus.OK.value(), "List success", data);
    }
}
