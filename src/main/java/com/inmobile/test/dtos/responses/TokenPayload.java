package com.inmobile.test.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.Date;

@Data
@AllArgsConstructor
public class TokenPayload {
    private String token;
    private Instant expiredTime;
}
