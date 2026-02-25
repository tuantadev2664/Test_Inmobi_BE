package com.inmobile.test.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class GoogleExchangeTokenResponse implements Serializable {
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private String scope;
    private String tokenType;
}
