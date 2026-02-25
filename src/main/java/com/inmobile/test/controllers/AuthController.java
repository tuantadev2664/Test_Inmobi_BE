package com.inmobile.test.controllers;

import com.inmobile.test.dtos.requests.CreateUserRequest;
import com.inmobile.test.dtos.requests.LoginRequest;
import com.inmobile.test.dtos.requests.RefreshTokenRequest;
import com.inmobile.test.dtos.responses.ApiResponse;
import com.inmobile.test.dtos.responses.CreateUserResponse;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.dtos.responses.TokenResponse;
import com.inmobile.test.services.AuthenticationService;
import com.inmobile.test.services.impls.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class AuthController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request) {

        var data = userService.login(request);
        return new ApiResponse<LoginResponse> (HttpStatus.OK.value(), "Login success", data);
    }

    @PostMapping("/register")
    ApiResponse<CreateUserResponse> register(@RequestBody @Valid CreateUserRequest request) throws Exception {

        var data = userService.register(request);
        return new ApiResponse<CreateUserResponse> (HttpStatus.OK.value(), "Register success", data);
    }

    @PostMapping("/refresh-token")
    ApiResponse<TokenResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request) throws Exception{
        var data = userService.refresh(request);
        return new ApiResponse<TokenResponse> (HttpStatus.OK.value(), "Refresh Token success", data);
    }

    @GetMapping("/login-google")
    ApiResponse<LoginResponse> loginGoogle(@RequestParam String code) throws Exception{
        var data = authenticationService.loginGoogle(code);

        return new ApiResponse<LoginResponse> (HttpStatus.OK.value(), "Login google success", data);
    }
}
