package com.stalstore.app.chat;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.MessagesApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DialogsActivity extends AppCompatActivity {
    private MessagesApi messagesApi;
    private SessionManager session;
    private DialogsAdapter dialogsAdapter;
    private ProgressBar progress;
    private long currentUserId;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialogs);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        currentUserId = session.getUserId();
        initViews();
        setupApi();
        loadDialogs();
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.dialogs_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadDialogs);
        }
        RecyclerView dialogsList = findViewById(R.id.dialogs_list);
        progress = findViewById(R.id.dialogs_progress);

        dialogsAdapter = new DialogsAdapter(currentUserId);
        dialogsList.setLayoutManager(new LinearLayoutManager(this));
        dialogsList.setAdapter(dialogsAdapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Диалоги");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        setupBottomNavigation();

        dialogsAdapter.setOnDialogClickListener(dialog -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("dialog_id", dialog.id);
            intent.putExtra("participant_username", getParticipantUsername(dialog));
            startActivity(intent);
        });
    }

    private void setupApi() {
        messagesApi = ApiClient.get(this).create(MessagesApi.class);
    }

    private void loadDialogs() {
        progress.setVisibility(View.VISIBLE);
        messagesApi.getDialogs(currentUserId).enqueue(new Callback<List<MessagesApi.DialogEntity>>() {
            @Override
            public void onResponse(Call<List<MessagesApi.DialogEntity>> call, Response<List<MessagesApi.DialogEntity>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    dialogsAdapter.setData(response.body());
                } else {
                    Toast.makeText(DialogsActivity.this, R.string.dialogs_load_error, Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<List<MessagesApi.DialogEntity>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(DialogsActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private String getParticipantUsername(MessagesApi.DialogEntity dialog) {
        if (dialog == null) return "";
        MessagesApi.UserSummary other = dialog.userA != null && dialog.userA.id != currentUserId
                ? dialog.userA
                : dialog.userB;
        return other != null && other.username != null ? other.username : getString(R.string.app_name);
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

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_chats);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_items) {
                startActivity(new Intent(this, com.stalstore.app.items.ItemsActivity.class));
                return true;
            } else if (itemId == R.id.nav_chats) {
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, com.stalstore.app.profile.ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void stopRefreshing() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }
}
