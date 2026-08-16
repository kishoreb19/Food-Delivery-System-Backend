package com.example.Food.Delivery.System.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDto {
    @Email(message = "Invalid email format") @NotBlank
    private String email;

    @NotBlank
    private String password;
}
