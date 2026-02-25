package com.inmobile.test.client;

import com.inmobile.test.dtos.responses.GoogleUserInfoResponse;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GoogleUserInfoClient {
    @GetExchange("/v1/userinfo")
    GoogleUserInfoResponse getUserInfo(@RequestHeader("Authorization") String authorization);
}
