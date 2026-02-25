package com.inmobile.test.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GuessResponse {
    private int systemNumber;
    private boolean win;
    private int userNumber;
}
