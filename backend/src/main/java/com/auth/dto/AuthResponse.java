package com.auth.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private boolean success;
    private String message;
    private String username;
    private Long userId;
    private String role;
    private String token;
}
