package com.inmobile.test.dtos.responses;

import lombok.Data;

import java.io.Serializable;

@Data
public class CreateUserResponse implements Serializable {
    private String email;
}
