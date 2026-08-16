package com.example.Food.Delivery.System.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponseDto {
    private LocalDateTime timestamp;
    private int status;
    private String error;      // e.g. "NOT_FOUND", "BAD_REQUEST"
    private String message;    // human-readable message
    private String path;       // which endpoint failed
    private List<String> validationErrors; // only populated for @Valid failures, else null
}