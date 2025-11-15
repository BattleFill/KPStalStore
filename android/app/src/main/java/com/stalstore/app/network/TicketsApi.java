package com.stalstore.app.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface TicketsApi {

    class TicketEntity {
        public long id;
        public String type;
        public String status;
        public String description;
        public Long targetUserId;
        public Long lotId;
        public Long messageId;
        public String createdAt;
    }

    class CreateTicketRequest {
        public String type;
        public String description;
        public Long targetUserId;
        public Long lotId;
        public Long messageId;
    }

    @POST("/api/tickets")
    Call<TicketEntity> create(@Query("authorId") long authorId,
                              @Body CreateTicketRequest body);
}
