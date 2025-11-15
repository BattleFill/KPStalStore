package com.stalstore.app.items;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.ItemsApi;
import com.stalstore.app.network.LotsApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemDetailActivity extends AppCompatActivity {
    private long itemId;
    private String itemName;
    private ItemsApi itemsApi;
    private LotsApi lotsApi;
    private SessionManager session;
    private LotsAdapter lotsAdapter;
    private ProgressBar progress;
    private TextView itemTitle, itemCategory, itemRarity, itemDescription;
    private ImageView itemImage;
    private Button createLotBtn;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        itemId = getIntent().getLongExtra("item_id", -1);
        itemName = getIntent().getStringExtra("item_name");
        
        if (itemId == -1) {
            Toast.makeText(this, "Ошибка: неверный ID предмета", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApi();
        refreshAll();
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.item_detail_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::refreshAll);
        }
        itemTitle = findViewById(R.id.item_detail_title);
        itemCategory = findViewById(R.id.item_detail_category);
        itemRarity = findViewById(R.id.item_detail_rarity);
        itemDescription = findViewById(R.id.item_detail_description);
        itemImage = findViewById(R.id.item_detail_image);
        progress = findViewById(R.id.item_detail_progress);
        createLotBtn = findViewById(R.id.item_detail_create_lot_btn);

        RecyclerView lotsList = findViewById(R.id.item_detail_lots);
        lotsAdapter = new LotsAdapter();
        lotsList.setLayoutManager(new LinearLayoutManager(this));
        lotsList.setAdapter(lotsAdapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(itemName != null ? itemName : "Предмет");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        createLotBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.stalstore.app.lots.CreateLotActivity.class);
            intent.putExtra("item_id", itemId);
            intent.putExtra("item_name", itemName);
            startActivity(intent);
        });
    }

    private void setupApi() {
        itemsApi = ApiClient.get(this).create(ItemsApi.class);
        lotsApi = ApiClient.get(this).create(LotsApi.class);
    }

    private void refreshAll() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        loadItemDetails();
        loadLots();
    }

    private void loadItemDetails() {
        itemsApi.getById(itemId).enqueue(new Callback<ItemsApi.ItemEntity>() {
            @Override
            public void onResponse(Call<ItemsApi.ItemEntity> call, Response<ItemsApi.ItemEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ItemsApi.ItemEntity item = response.body();
                    itemTitle.setText(item.name);
                    itemCategory.setText(item.category);
                    itemRarity.setText(item.rarity);
                    itemDescription.setText(item.description);
                    
                    String imagePayload = item.imageThumb != null && !item.imageThumb.isEmpty()
                            ? item.imageThumb
                            : item.imageMedium;
                    if (imagePayload != null && !imagePayload.isEmpty()) {
                        try {
                            byte[] imageBytes = Base64.decode(imagePayload, Base64.DEFAULT);
                            Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                            itemImage.setImageBitmap(bitmap);
                        } catch (Exception e) {
                            itemImage.setImageResource(R.drawable.ic_launcher_foreground);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ItemsApi.ItemEntity> call, Throwable t) {
                Toast.makeText(ItemDetailActivity.this, "Ошибка загрузки предмета", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadLots() {
        progress.setVisibility(View.VISIBLE);
        lotsApi.list(itemId, "ACTIVE", 0, 20).enqueue(new Callback<LotsApi.Page<LotsApi.LotEntity>>() {
            @Override
            public void onResponse(Call<LotsApi.Page<LotsApi.LotEntity>> call, Response<LotsApi.Page<LotsApi.LotEntity>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    lotsAdapter.setData(response.body().content);
                } else {
                    Toast.makeText(ItemDetailActivity.this, "Ошибка загрузки лотов", Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<LotsApi.Page<LotsApi.LotEntity>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ItemDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.item_detail_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            session.clearToken();
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void stopRefreshing() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }
}
