package com.stalstore.app.profile;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.TextInputLayout;
import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.items.LotDetailActivity;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.LotsApi;
import com.stalstore.app.network.ReviewsApi;
import com.stalstore.app.network.UsersApi;
import com.stalstore.app.network.TicketsApi;
import com.stalstore.app.settings.SettingsActivity;
import com.stalstore.app.util.ValidationUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ProfileActivity extends AppCompatActivity {
    private static final int PICK_AVATAR_REQUEST = 101;
    private UsersApi usersApi;
    private LotsApi lotsApi;
    private SessionManager session;
    private CircularProgressIndicator progress;
    private ImageView avatar;
    private TextView username;
    private TextView email;
    private TextView rating;
    private TextView totalSales;
    private TextView totalPurchases;
    private TextView joinedAt;
    private TextView activeLots;
    private TextView totalBids;
    private TextView acceptedBids;
    private TextView totalEarnings;
    private TextView totalSpent;
    private MaterialButton settingsButton;
    private MaterialButton createLotButton;
    private MaterialButton changeAvatarButton;
    private MaterialButton changeUsernameButton;
    private MaterialButton changePasswordButton;
    private MaterialButton contactSupportButton;
    private RecyclerView myLotsList;
    private TextView myLotsEmpty;
    private LinearProgressIndicator myLotsProgress;
    private MyLotsAdapter myLotsAdapter;
    private ChipGroup myLotsFilter;
    private String currentLotsFilter = null;
    private RecyclerView reviewsList;
    private TextView reviewsEmpty;
    private ReviewsAdapter reviewsAdapter;
    private ReviewsApi reviewsApi;
    private TicketsApi ticketsApi;
    private SwipeRefreshLayout swipeRefreshLayout;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        initViews();
        setupApi();
        refreshAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyLots();
        loadReviews();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_AVATAR_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] imageBytes = baos.toByteArray();
                String base64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP);
                uploadAvatar(base64);
            } catch (IOException e) {
                Toast.makeText(this, R.string.profile_change_avatar_error, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.profile_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::refreshAll);
        }
        progress = findViewById(R.id.profile_progress);
        avatar = findViewById(R.id.profile_avatar);
        username = findViewById(R.id.profile_username);
        email = findViewById(R.id.profile_email);
        rating = findViewById(R.id.profile_rating);
        totalSales = findViewById(R.id.profile_total_sales);
        totalPurchases = findViewById(R.id.profile_total_purchases);
        joinedAt = findViewById(R.id.profile_joined_at);
        settingsButton = findViewById(R.id.profile_settings_button);
        activeLots = findViewById(R.id.profile_active_lots);
        totalBids = findViewById(R.id.profile_total_bids);
        acceptedBids = findViewById(R.id.profile_accepted_bids);
        totalEarnings = findViewById(R.id.profile_total_earnings);
        totalSpent = findViewById(R.id.profile_total_spent);
        myLotsProgress = findViewById(R.id.profile_my_lots_progress);
        myLotsEmpty = findViewById(R.id.profile_my_lots_empty);
        myLotsList = findViewById(R.id.profile_my_lots_list);
        myLotsFilter = findViewById(R.id.profile_my_lots_filter);
        createLotButton = findViewById(R.id.profile_my_lots_create_btn);
        changeAvatarButton = findViewById(R.id.profile_change_avatar_button);
        changeUsernameButton = findViewById(R.id.profile_change_username_button);
        changePasswordButton = findViewById(R.id.profile_change_password_button);
        contactSupportButton = findViewById(R.id.profile_contact_support_button);
        reviewsEmpty = findViewById(R.id.profile_reviews_empty);
        reviewsList = findViewById(R.id.profile_reviews_list);
        reviewsAdapter = new ReviewsAdapter();
        reviewsList.setLayoutManager(new LinearLayoutManager(this));
        reviewsList.setAdapter(reviewsAdapter);
        View interactionCard = findViewById(R.id.profile_interaction_card);
        if (interactionCard != null) {
            interactionCard.setVisibility(View.GONE);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.profile_screen_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }

        setupBottomNavigation();

        MaterialButton logoutButton = findViewById(R.id.profile_logout_button);
        logoutButton.setOnClickListener(v -> {
            session.clearToken();
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
        });

        settingsButton.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        changeAvatarButton.setOnClickListener(v -> pickAvatarImage());
        changeUsernameButton.setOnClickListener(v -> showChangeUsernameDialog());
        changePasswordButton.setOnClickListener(v -> showChangePasswordDialog());
        contactSupportButton.setOnClickListener(v -> showSupportDialog());

        createLotButton.setOnClickListener(v ->
                startActivity(new Intent(this, com.stalstore.app.items.ItemsActivity.class)));

        myLotsAdapter = new MyLotsAdapter();
        myLotsAdapter.setListener(new MyLotsAdapter.OnLotActionListener() {
            @Override
            public void onOpenDetails(LotsApi.LotEntity lot) {
                openLotDetails(lot);
            }

            @Override
            public void onReserve(LotsApi.LotEntity lot) {
                reserveLot(lot);
            }

            @Override
            public void onMarkSold(LotsApi.LotEntity lot) {
                markLotSold(lot);
            }

            @Override
            public void onCancel(LotsApi.LotEntity lot) {
                cancelLot(lot);
            }
        });
        myLotsList.setLayoutManager(new LinearLayoutManager(this));
        myLotsList.setAdapter(myLotsAdapter);

        if (myLotsFilter != null) {
            myLotsFilter.setOnCheckedStateChangeListener((group, ids) -> {
                currentLotsFilter = mapFilter(group.getCheckedChipId());
                loadMyLots();
            });
        }
    }

    private void setupApi() {
        retrofit2.Retrofit retrofit = ApiClient.get(this);
        usersApi = retrofit.create(UsersApi.class);
        lotsApi = retrofit.create(LotsApi.class);
        reviewsApi = retrofit.create(ReviewsApi.class);
        ticketsApi = retrofit.create(TicketsApi.class);
    }

    private void refreshAll() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        loadProfile();
        loadStats();
        loadMyLots();
        loadReviews();
    }

    private void loadProfile() {
        progress.setVisibility(View.VISIBLE);
        usersApi.getCurrentUserProfile().enqueue(new Callback<UsersApi.UserProfile>() {
            @Override
            public void onResponse(Call<UsersApi.UserProfile> call, Response<UsersApi.UserProfile> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    displayProfile(response.body());
                } else {
                    Toast.makeText(ProfileActivity.this, R.string.profile_load_error, Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<UsersApi.UserProfile> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void loadStats() {
        usersApi.getCurrentUserStats().enqueue(new Callback<UsersApi.UserStats>() {
            @Override
            public void onResponse(Call<UsersApi.UserStats> call, Response<UsersApi.UserStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayStats(response.body());
                } else {
                    Toast.makeText(ProfileActivity.this, R.string.profile_stats_error, Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<UsersApi.UserStats> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, R.string.profile_stats_error, Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void loadReviews() {
        if (reviewsApi == null) return;
        long userId = session.getUserId();
        reviewsApi.getReviews(userId).enqueue(new Callback<List<ReviewsApi.ReviewEntity>>() {
            @Override
            public void onResponse(Call<List<ReviewsApi.ReviewEntity>> call, Response<List<ReviewsApi.ReviewEntity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ReviewsApi.ReviewEntity> reviews = response.body();
                    reviewsAdapter.setData(reviews);
                    boolean empty = reviews.isEmpty();
                    if (reviewsEmpty != null) {
                        reviewsEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                    }
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<List<ReviewsApi.ReviewEntity>> call, Throwable t) {
                // ignore silently
                stopRefreshing();
            }
        });
    }

    private void displayProfile(UsersApi.UserProfile profile) {
        username.setText(profile.username);
        email.setText(profile.email);
        rating.setText(formatRating(profile.rating));
        totalSales.setText(getString(R.string.profile_sales_format, profile.totalSales));
        totalPurchases.setText(getString(R.string.profile_purchases_format, profile.totalPurchases));
        joinedAt.setText(getString(R.string.profile_joined_format, formatDate(profile.joinedAt)));

        if (profile.avatarData != null && !profile.avatarData.isEmpty()) {
            try {
                byte[] imageBytes = Base64.decode(profile.avatarData, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                avatar.setImageBitmap(bitmap);
            } catch (Exception e) {
                avatar.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            avatar.setImageResource(R.drawable.ic_launcher_foreground);
        }
    }

    private void displayStats(UsersApi.UserStats stats) {
        activeLots.setText(getString(R.string.profile_active_lots_format, stats.activeLots));
        totalBids.setText(getString(R.string.profile_total_bids_format, stats.totalBids));
        acceptedBids.setText(getString(R.string.profile_accepted_bids_format, stats.acceptedBids));
        totalEarnings.setText(getString(R.string.profile_total_earnings_format, formatPrice(stats.totalEarnings)));
        totalSpent.setText(getString(R.string.profile_total_spent_format, formatPrice(stats.totalSpent)));
    }

    private void loadMyLots() {
        if (lotsApi == null || myLotsAdapter == null) {
            return;
        }
        if (myLotsProgress != null) {
            myLotsProgress.setVisibility(View.VISIBLE);
        }
        lotsApi.myLots(currentLotsFilter, 0, 20).enqueue(new retrofit2.Callback<LotsApi.Page<LotsApi.LotEntity>>() {
            @Override
            public void onResponse(retrofit2.Call<LotsApi.Page<LotsApi.LotEntity>> call, retrofit2.Response<LotsApi.Page<LotsApi.LotEntity>> response) {
                if (myLotsProgress != null) {
                    myLotsProgress.setVisibility(View.GONE);
                }
                if (response.isSuccessful() && response.body() != null) {
                    List<LotsApi.LotEntity> items = response.body().content;
                    myLotsAdapter.setData(items);
                    boolean isEmpty = items == null || items.isEmpty();
                    if (myLotsEmpty != null) {
                        myLotsEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                    }
                } else {
                    showMyLotsError();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(retrofit2.Call<LotsApi.Page<LotsApi.LotEntity>> call, Throwable t) {
                if (myLotsProgress != null) {
                    myLotsProgress.setVisibility(View.GONE);
                }
                showMyLotsError();
                stopRefreshing();
            }
        });
    }

    private void showMyLotsError() {
        if (myLotsEmpty != null && (myLotsAdapter == null || myLotsAdapter.getItemCount() == 0)) {
            myLotsEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, R.string.profile_my_lots_error_load, Toast.LENGTH_SHORT).show();
    }

    private String formatDate(String date) {
        if (date == null || date.isEmpty()) {
            return "";
        }
        try {
            return date.substring(0, 10);
        } catch (Exception e) {
            return date;
        }
    }

    private String formatPrice(double price) {
        return currencyFormat.format(price);
    }

    private String formatRating(double value) {
        if (value <= 0) {
            return getString(R.string.profile_rating_placeholder);
        }
        return getString(R.string.profile_rating_format, value);
    }

    private void stopRefreshing() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void reserveLot(LotsApi.LotEntity lot) {
        if (lot == null || lot.id == null || lotsApi == null) return;
        executeLotAction(lotsApi.reserve(lot.id, 24), R.string.profile_my_lot_action_reserve_success);
    }

    private void markLotSold(LotsApi.LotEntity lot) {
        if (lot == null || lot.id == null || lotsApi == null) return;
        executeLotAction(lotsApi.markSold(lot.id), R.string.profile_my_lot_action_sold_success);
    }

    private void cancelLot(LotsApi.LotEntity lot) {
        if (lot == null || lot.id == null || lotsApi == null) return;
        executeLotAction(lotsApi.cancel(lot.id), R.string.profile_my_lot_action_cancel_success);
    }

    private void executeLotAction(Call<LotsApi.LotEntity> call, int successMessage) {
        if (call == null) return;
        if (myLotsProgress != null) {
            myLotsProgress.setVisibility(View.VISIBLE);
        }
        call.enqueue(new Callback<LotsApi.LotEntity>() {
            @Override
            public void onResponse(Call<LotsApi.LotEntity> call, Response<LotsApi.LotEntity> response) {
                if (myLotsProgress != null) {
                    myLotsProgress.setVisibility(View.GONE);
                }
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, successMessage, Toast.LENGTH_SHORT).show();
                    loadMyLots();
                } else {
                    showLotActionError();
                }
            }

            @Override
            public void onFailure(Call<LotsApi.LotEntity> call, Throwable t) {
                if (myLotsProgress != null) {
                    myLotsProgress.setVisibility(View.GONE);
                }
                showLotActionError();
            }
        });
    }

    private void showLotActionError() {
        Toast.makeText(this, R.string.profile_my_lot_action_error, Toast.LENGTH_SHORT).show();
    }

    private void openLotDetails(LotsApi.LotEntity lot) {
        if (lot == null || lot.id == null) return;
        Intent intent = new Intent(this, LotDetailActivity.class);
        intent.putExtra("lot_id", lot.id);
        startActivity(intent);
    }

    private String mapFilter(int chipId) {
        if (chipId == R.id.profile_my_lots_filter_active) {
            return "ACTIVE";
        } else if (chipId == R.id.profile_my_lots_filter_reserved) {
            return "RESERVED";
        } else if (chipId == R.id.profile_my_lots_filter_sold) {
            return "SOLD";
        }
        return null;
    }

    private void pickAvatarImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_AVATAR_REQUEST);
    }

    private void uploadAvatar(String base64) {
        if (usersApi == null || base64 == null || base64.isEmpty()) {
            Toast.makeText(this, R.string.profile_change_avatar_error, Toast.LENGTH_SHORT).show();
            return;
        }
        progress.setVisibility(View.VISIBLE);
        UsersApi.UpdateAvatarRequest request = new UsersApi.UpdateAvatarRequest();
        request.avatarData = base64;
        usersApi.updateAvatar(request).enqueue(new Callback<UsersApi.UserProfile>() {
            @Override
            public void onResponse(Call<UsersApi.UserProfile> call, Response<UsersApi.UserProfile> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    displayProfile(response.body());
                    Toast.makeText(ProfileActivity.this, R.string.profile_change_avatar_success, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, R.string.profile_change_avatar_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UsersApi.UserProfile> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangeUsernameDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_change_username, null);
        TextInputLayout usernameLayout = view.findViewById(R.id.layout_change_username);
        TextInputEditText usernameInput = view.findViewById(R.id.input_new_username);
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_change_username_button)
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String newUsername = usernameInput.getText() != null ? usernameInput.getText().toString().trim() : "";
            if (!ValidationUtils.isUsernameValid(newUsername)) {
                if (usernameLayout != null) {
                    usernameLayout.setError(getString(R.string.username_error));
                }
                return;
            }
            if (usernameLayout != null) {
                usernameLayout.setError(null);
            }
            submitCredentialsUpdate(newUsername, null, null, R.string.profile_change_username_success);
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void showChangePasswordDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        TextInputEditText currentInput = view.findViewById(R.id.input_current_password);
        TextInputEditText newInput = view.findViewById(R.id.input_new_password);
        TextInputLayout currentLayout = view.findViewById(R.id.layout_current_password);
        TextInputLayout newLayout = view.findViewById(R.id.layout_new_password);
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_change_password_button)
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String current = currentInput.getText() != null ? currentInput.getText().toString() : "";
            String next = newInput.getText() != null ? newInput.getText().toString() : "";
            boolean hasError = false;
            if (current.isEmpty()) {
                if (currentLayout != null) {
                    currentLayout.setError(getString(R.string.profile_current_password_error));
                }
                hasError = true;
            } else if (currentLayout != null) {
                currentLayout.setError(null);
            }
            if (!ValidationUtils.isPasswordStrong(next)) {
                if (newLayout != null) {
                    newLayout.setError(getString(R.string.password_requirements, ValidationUtils.PASSWORD_MIN_LENGTH));
                }
                hasError = true;
            } else if (newLayout != null) {
                newLayout.setError(null);
            }
            if (hasError) {
                return;
            }
            submitCredentialsUpdate(null, current, next, R.string.profile_change_password_success);
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void showSupportDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_contact_support, null);
        TextInputLayout messageLayout = view.findViewById(R.id.support_message_layout);
        TextInputEditText messageInput = view.findViewById(R.id.support_message_input);
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_support_dialog_title)
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.profile_support_send, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String body = messageInput.getText() != null ? messageInput.getText().toString().trim() : "";
            if (body.length() < 10) {
                if (messageLayout != null) {
                    messageLayout.setError(getString(R.string.profile_support_message_hint));
                }
                return;
            }
            if (messageLayout != null) {
                messageLayout.setError(null);
            }
            sendSupportTicket(body);
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void sendSupportTicket(String description) {
        if (ticketsApi == null) {
            Toast.makeText(this, R.string.profile_support_error, Toast.LENGTH_SHORT).show();
            return;
        }
        long authorId = session.getUserId();
        if (authorId <= 0) {
            Toast.makeText(this, R.string.profile_support_error, Toast.LENGTH_SHORT).show();
            return;
        }
        TicketsApi.CreateTicketRequest request = new TicketsApi.CreateTicketRequest();
        request.type = "SUPPORT";
        request.description = description;
        ticketsApi.create(authorId, request).enqueue(new retrofit2.Callback<TicketsApi.TicketEntity>() {
            @Override
            public void onResponse(retrofit2.Call<TicketsApi.TicketEntity> call, retrofit2.Response<TicketsApi.TicketEntity> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, R.string.profile_support_success, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, R.string.profile_support_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<TicketsApi.TicketEntity> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, R.string.profile_support_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void submitCredentialsUpdate(String newUsername, String currentPassword, String newPassword, int successMessage) {
        if (usersApi == null) return;
        progress.setVisibility(View.VISIBLE);
        UsersApi.UpdateCredentialsRequest request = new UsersApi.UpdateCredentialsRequest();
        request.username = newUsername;
        request.currentPassword = currentPassword;
        request.newPassword = newPassword;
        usersApi.updateCredentials(request).enqueue(new Callback<UsersApi.UserProfile>() {
            @Override
            public void onResponse(Call<UsersApi.UserProfile> call, Response<UsersApi.UserProfile> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    displayProfile(response.body());
                    loadStats();
                    Toast.makeText(ProfileActivity.this, successMessage, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, R.string.profile_change_credentials_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UsersApi.UserProfile> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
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

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_items) {
                startActivity(new Intent(this, com.stalstore.app.items.ItemsActivity.class));
                return true;
            } else if (itemId == R.id.nav_chats) {
                startActivity(new Intent(this, com.stalstore.app.chat.DialogsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }
}
