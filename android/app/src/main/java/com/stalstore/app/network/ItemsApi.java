package com.stalstore.app.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ItemsApi {
    class ItemEntity {
        public long id;
        public String name;
        public String category;
        public String rarity;
        public String description;
        public String imageThumb; // base64 encoded thumbnail from backend
        public String imageMedium;
    }
    class Page<T> { public List<T> content; public int number; public int size; public long totalElements; }

    @GET("/api/items")
    Call<Page<ItemEntity>> list(@Query("q") String q,
                                @Query("category") String category,
                                @Query("rarity") String rarity,
                                @Query("page") int page,
                                @Query("size") int size);
    
    @GET("/api/items/{id}")
    Call<ItemEntity> getById(@retrofit2.http.Path("id") long id);
}
