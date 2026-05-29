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
import lombok.extern.slf4j.Slf4j;

import org.jspecify.annotations.Nullable;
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
@Slf4j(topic = "PAYMENT-CONTROLLER")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/buy-turns")
    ApiResponse<PaymentResponse> buy(@RequestBody @Nullable @Valid PaymentRequest request, @AuthenticationPrincipal Jwt jwt, HttpServletRequest httpRequest) throws Exception {
        var userId = jwt.getSubject();
        String ipAddr = PaymentConfiguration.getIpAddress(httpRequest);
        var data = paymentService.createPayment(ipAddr, Long.valueOf(userId));
        return new ApiResponse<PaymentResponse> (HttpStatus.OK.value(), "success", data);
    }

    @GetMapping("/transaction")
    ApiResponse<String> transaction(@RequestParam Map<String, String> vnpParams) throws Exception {

        log.info("Received transaction callback with params: {}", vnpParams);

        String vnpSecureHash = vnpParams.remove("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHashType");

        String computedHash = PaymentConfiguration.hashAllFields(vnpParams);
        if (!computedHash.equals(vnpSecureHash)) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), "Invalid signature", null);
        }

        String responseCode = vnpParams.get("vnp_ResponseCode");
        String orderInfo = vnpParams.get("vnp_OrderInfo");
        if (orderInfo == null) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), "Missing order info", null);
        }

        long userId;
        try {
            userId = Long.parseLong(orderInfo.split(":")[1].trim());
        } catch (NumberFormatException e) {
            return new ApiResponse<>(HttpStatus.BAD_REQUEST.value(), "Invalid order info", null);
        }

        var data = paymentService.handleCallback(responseCode, userId);
        return new ApiResponse<>(HttpStatus.OK.value(), "success", data);
    }
}
