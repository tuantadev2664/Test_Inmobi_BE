package com.inmobile.test.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;

@Data
public class LoginRequest implements Serializable {
    @NotBlank(message = "Email cannot be blank")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Length(min = 6, message = "Password must be greater than 6 character")
    private String password;
}
