package com.stalstore.app.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ReviewsApi {
    class ReviewEntity {
        public long id;
        public UserSummary author;
        public int rating;
        public String comment;
        public String createdAt;
    }

    class UserSummary {
        public long id;
        public String username;
        public String avatarData;
    }

    class CreateReviewRequest {
        public int rating;
        public String comment;
    }

    @GET("/api/reviews/users/{userId}")
    Call<List<ReviewEntity>> getReviews(@Path("userId") long userId);

    @POST("/api/reviews")
    Call<ReviewEntity> createReview(@Query("authorId") long authorId,
                                    @Query("targetId") long targetId,
                                    @Body CreateReviewRequest body);
}
