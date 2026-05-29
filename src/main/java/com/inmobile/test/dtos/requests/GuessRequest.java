package com.inmobile.test.dtos.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class GuessRequest {
    @Min(value = 1, message = "Number must be between 1 and 5")
    @Max(value = 5, message = "Number must be between 1 and 5")
    private int userNumber;
}
