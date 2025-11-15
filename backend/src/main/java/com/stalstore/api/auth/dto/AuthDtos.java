package com.stalstore.api.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public static class RegisterRequest {
        @Email
        @NotBlank
        public String email;
        @NotBlank
        public String username;
        @NotBlank
        public String password;
    }

    public static class LoginRequest {
        @NotBlank
        public String login; // email or username
        @NotBlank
        public String password;
    }

    public static class TokenResponse {
        public String accessToken;
        public String refreshToken;
        public String tokenType = "Bearer";
        public TokenResponse(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
    }
    public static class RefreshRequest {
        @NotBlank
        public String refreshToken;
    }
}


