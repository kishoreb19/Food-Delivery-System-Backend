package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupRequestDto {
    @NotBlank
    private String name;

    @Email(message = "Invalid email format") @NotBlank
    private String email;

    @Size(min = 6) @NotBlank
    private String password;

    @NotNull
    private Role role;
}
