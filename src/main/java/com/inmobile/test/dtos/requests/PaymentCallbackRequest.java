package com.inmobile.test.dtos.requests;

import lombok.Data;

@Data
public class PaymentCallbackRequest {
    private String orderInfo;
    private String responseCode;
}