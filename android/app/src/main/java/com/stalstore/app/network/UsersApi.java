package com.stalstore.app.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UsersApi {
    class UserProfile {
        public long id;
        public String username;
        public String email;
        public String avatarData; // base64 encoded avatar
        public double rating;
        public int totalSales;
        public int totalPurchases;
        public String joinedAt;
        public String lastActiveAt;
    }
    
    class UserStats {
        public int activeLots;
        public int soldLots;
        public int totalBids;
        public int acceptedBids;
        public double totalEarnings;
        public double totalSpent;
    }
    
    class UpdateCredentialsRequest {
        public String username;
        public String email;
        public String currentPassword;
        public String newPassword;
    }

    class UpdateAvatarRequest {
        public String avatarData;
    }

    @GET("/api/users/profile")
    Call<UserProfile> getCurrentUserProfile();
    
    @GET("/api/users/{userId}/profile")
    Call<UserProfile> getUserProfile(@Path("userId") long userId);
    
    @GET("/api/users/profile/stats")
    Call<UserStats> getCurrentUserStats();
    
    @GET("/api/users/{userId}/stats")
    Call<UserStats> getUserStats(@Path("userId") long userId);

    @PUT("/api/users/profile/credentials")
    Call<UserProfile> updateCredentials(@Body UpdateCredentialsRequest request);

    @PUT("/api/users/profile/avatar")
    Call<UserProfile> updateAvatar(@Body UpdateAvatarRequest request);
}




