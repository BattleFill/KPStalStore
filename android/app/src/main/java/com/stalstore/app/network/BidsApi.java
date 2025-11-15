package com.stalstore.app.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BidsApi {
    class BidEntity {
        public long id;
        public long lotId;
        public long bidderId;
        public String bidderUsername;
        public double amount;
        public String message;
        public String status; // ACTIVE, ACCEPTED, REJECTED, EXPIRED
        public String createdAt;
        public String updatedAt;
        public String expiresAt;
    }
    
    class Page<T> { 
        public List<T> content; 
        public int number; 
        public int size; 
        public long totalElements; 
    }

    @GET("/api/lots/{lotId}/bids")
    Call<Page<BidEntity>> getBidsByLot(@Path("lotId") long lotId, @Query("page") int page, @Query("size") int size);
    
    @POST("/api/lots/{lotId}/bids")
    Call<BidEntity> createBid(@Path("lotId") long lotId, @Body CreateBidRequest request);
    
    @POST("/api/bids/{bidId}/accept")
    Call<BidEntity> acceptBid(@Path("bidId") long bidId);
    
    @POST("/api/bids/{bidId}/reject")
    Call<BidEntity> rejectBid(@Path("bidId") long bidId);
    
    class CreateBidRequest {
        public double amount;
        public String message; // optional message to seller
    }
}


