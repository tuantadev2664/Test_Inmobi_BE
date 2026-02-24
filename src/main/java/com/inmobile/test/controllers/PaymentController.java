package com.inmobile.test.controllers;

import com.inmobile.test.configuration.PaymentConfiguration;
import com.inmobile.test.dtos.requests.GuessRequest;
import com.inmobile.test.dtos.requests.PaymentRequest;
import com.inmobile.test.dtos.responses.ApiResponse;
import com.inmobile.test.dtos.responses.GuessResponse;
import com.inmobile.test.dtos.responses.PaymentResponse;
import com.inmobile.test.services.PaymentService;
import com.inmobile.test.services.impls.UserService;
import com.nimbusds.jose.shaded.gson.Gson;
import com.nimbusds.jose.shaded.gson.JsonObject;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/buy-turns")
    ApiResponse<PaymentResponse> buy(@RequestBody @Valid PaymentRequest request, @AuthenticationPrincipal Jwt jwt, HttpServletRequest httpRequest) throws Exception {
        var userId = jwt.getSubject();
        String ipAddr = PaymentConfiguration.getIpAddress(httpRequest);
        var data = paymentService.createPayment(ipAddr, Long.valueOf(userId));
        return new ApiResponse<PaymentResponse> (HttpStatus.OK.value(), "success", data);
    }

    @GetMapping("/transaction")
    ApiResponse<String> transaction(@RequestParam(value = "vnp_OrderInfo") String orderInfo, @RequestParam(value = "vnp_ResponseCode") String responseCode) throws Exception {

        Long userId = Long.valueOf(orderInfo.split(":")[1].trim());
        var data = paymentService.handleCallback(responseCode, userId);
        return new ApiResponse<>(HttpStatus.OK.value(), "success", data);
    }
}
