package com.stalstore.app.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface LotsApi {
    class LotEntity {
        public Long id;
        public Long itemId;
        public Long sellerId;
        public String sellerUsername;
        public String title;
        public String description;
        public Double price;
        public Double maxBidAmount;
        public String status; // ACTIVE, RESERVED, SOLD, CANCELLED
        public String createdAt;
        public String reservedUntil;
        public String imageData; // base64 encoded item preview
    }
    
    class Page<T> { 
        public List<T> content; 
        public int number; 
        public int size; 
        public long totalElements; 
    }

    @GET("/api/lots")
    Call<Page<LotEntity>> list(@Query("itemId") Long itemId, @Query("status") String status, 
                              @Query("page") int page, @Query("size") int size);
    
    @GET("/api/lots/{id}")
    Call<LotEntity> getById(@Path("id") long id);
    
    @POST("/api/lots")
    Call<LotEntity> create(@Body CreateLotRequest request);

    @GET("/api/lots/mine")
    Call<Page<LotEntity>> myLots(@Query("status") String status,
                                 @Query("page") int page,
                                 @Query("size") int size);

    @POST("/api/lots/{id}/reserve")
    Call<LotEntity> reserve(@Path("id") long id, @Query("hours") int hours);

    @POST("/api/lots/{id}/sold")
    Call<LotEntity> markSold(@Path("id") long id);

    @POST("/api/lots/{id}/cancel")
    Call<LotEntity> cancel(@Path("id") long id);
    
    class CreateLotRequest {
        public long itemId;
        public String title;
        public String description;
        public double price;
        public String imageData; // base64 encoded image
    }
}
