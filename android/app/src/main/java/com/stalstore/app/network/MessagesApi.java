package com.stalstore.app.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MessagesApi {

    class UserSummary {
        public long id;
        public String username;
        public String email;
        public String role;
        public String avatarData;
    }

    class DialogEntity {
        public long id;
        public UserSummary userA;
        public UserSummary userB;
        public String lastMessageAt;
        public String createdAt;

        // Optional fields for future enhancements (may be null)
        public String lastMessage;
        public String lotTitle;
        public int unreadCount;
    }

    class MessageEntity {
        public long id;
        public DialogEntity dialog;
        public UserSummary sender;
        public String body;
        public String createdAt;
        public String imageData;
    }

    class SendMessageRequest {
        public String body;
        public String imageData;
    }

    @GET("/api/chats/dialogs")
    Call<List<DialogEntity>> getDialogs(@Query("userId") long userId);

    @POST("/api/chats/dialogs")
    Call<DialogEntity> createDialog(@Query("userAId") long userAId,
                                    @Query("userBId") long userBId);

    @GET("/api/chats/dialogs/{dialogId}/messages")
    Call<List<MessageEntity>> getMessages(@Path("dialogId") long dialogId);

    @POST("/api/chats/dialogs/{dialogId}/messages")
    Call<MessageEntity> sendMessage(@Path("dialogId") long dialogId,
                                    @Query("senderId") long senderId,
                                    @Body SendMessageRequest body);
}
