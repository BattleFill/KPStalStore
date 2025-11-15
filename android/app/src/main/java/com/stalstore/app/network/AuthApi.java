package com.stalstore.app.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {
    class RegisterRequest { public String email; public String username; public String password; }
    class LoginRequest { public String login; public String password; }
    class TokenResponse { public String accessToken; public String refreshToken; public String tokenType; }

    @POST("/auth/register")
    Call<Void> register(@Body RegisterRequest body);

    @POST("/auth/login")
    Call<TokenResponse> login(@Body LoginRequest body);
}






