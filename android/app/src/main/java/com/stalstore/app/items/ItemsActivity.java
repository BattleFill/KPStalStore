package com.stalstore.app.items;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.chat.DialogsActivity;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.ItemsApi;
import com.stalstore.app.profile.ProfileActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemsActivity extends AppCompatActivity {
    private ItemsAdapter adapter;
    private ItemsApi api;
    private ProgressBar progress;
    private SessionManager session;
    private EditText searchInput;
    private MaterialAutoCompleteTextView categoryFilter;
    private MaterialAutoCompleteTextView rarityFilter;
    private String selectedCategory;
    private String selectedRarity;
    private String currentQuery = "";
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        initViews();
        setupBottomNavigation();
        setupApi();
        loadItems();
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.items_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadItems);
        }
        RecyclerView list = findViewById(R.id.items_list);
        progress = findViewById(R.id.items_progress);
        searchInput = findViewById(R.id.items_search);
        categoryFilter = findViewById(R.id.items_filter_category);
        rarityFilter = findViewById(R.id.items_filter_rarity);

        adapter = new ItemsAdapter();
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("StalStore");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                currentQuery = s.toString();
                loadItems();
            }
        });

        setupFilters();
    }

    private void setupFilters() {
        categoryFilter.setSimpleItems(getResources().getStringArray(R.array.item_category_options));
        categoryFilter.setText(getString(R.string.items_filter_category_any), false);
        categoryFilter.setKeyListener(null);
        categoryFilter.setOnClickListener(v -> categoryFilter.showDropDown());
        categoryFilter.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) categoryFilter.showDropDown();
        });
        categoryFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = mapCategoryValue((String) parent.getItemAtPosition(position));
            loadItems();
        });

        rarityFilter.setSimpleItems(getResources().getStringArray(R.array.item_rarity_options));
        rarityFilter.setText(getString(R.string.items_filter_rarity_any), false);
        rarityFilter.setKeyListener(null);
        rarityFilter.setOnClickListener(v -> rarityFilter.showDropDown());
        rarityFilter.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) rarityFilter.showDropDown();
        });
        rarityFilter.setOnItemClickListener((parent, view, position, id) -> {
            selectedRarity = mapRarityValue((String) parent.getItemAtPosition(position));
            loadItems();
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_items);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_items) {
                return true;
            } else if (itemId == R.id.nav_chats) {
                startActivity(new Intent(this, DialogsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupApi() {
        api = ApiClient.get(this).create(ItemsApi.class);
    }

    private void loadItems() {
        progress.setVisibility(View.VISIBLE);
        api.list(currentQuery, selectedCategory, selectedRarity, 0, 20)
                .enqueue(new Callback<ItemsApi.Page<ItemsApi.ItemEntity>>() {
                    @Override
                    public void onResponse(Call<ItemsApi.Page<ItemsApi.ItemEntity>> call, Response<ItemsApi.Page<ItemsApi.ItemEntity>> response) {
                        progress.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            adapter.setData(response.body().content);
                        } else {
                            Toast.makeText(ItemsActivity.this, R.string.items_load_error, Toast.LENGTH_SHORT).show();
                        }
                        stopRefreshing();
                    }

                    @Override
                    public void onFailure(Call<ItemsApi.Page<ItemsApi.ItemEntity>> call, Throwable t) {
                        progress.setVisibility(View.GONE);
                        Toast.makeText(ItemsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                        stopRefreshing();
                    }
                });
    }

    private String mapCategoryValue(String displayValue) {
        if (displayValue == null || displayValue.equals(getString(R.string.items_filter_category_any))) {
            return null;
        } else if (displayValue.equals(getString(R.string.items_filter_category_weapon))) {
            return "WEAPON";
        } else if (displayValue.equals(getString(R.string.items_filter_category_armor))) {
            return "ARMOR";
        } else if (displayValue.equals(getString(R.string.items_filter_category_gadget))) {
            return "GADGET";
        } else if (displayValue.equals(getString(R.string.items_filter_category_utility))) {
            return "UTILITY";
        }
        return null;
    }

    private String mapRarityValue(String displayValue) {
        if (displayValue == null || displayValue.equals(getString(R.string.items_filter_rarity_any))) {
            return null;
        } else if (displayValue.equals(getString(R.string.items_filter_rarity_common))) {
            return "COMMON";
        } else if (displayValue.equals(getString(R.string.items_filter_rarity_rare))) {
            return "RARE";
        } else if (displayValue.equals(getString(R.string.items_filter_rarity_epic))) {
            return "EPIC";
        } else if (displayValue.equals(getString(R.string.items_filter_rarity_legendary))) {
            return "LEGENDARY";
        }
        return null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.items_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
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
