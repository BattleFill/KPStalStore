package com.stalstore.app.profile;

import android.content.Intent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.chat.ChatActivity;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.MessagesApi;
import com.stalstore.app.network.ReviewsApi;
import com.stalstore.app.network.TicketsApi;
import com.stalstore.app.network.UsersApi;
import com.stalstore.app.util.ValidationUtils;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserProfileActivity extends AppCompatActivity {
    private static final int REVIEW_COMMENT_MIN_LENGTH = 10;
    private static final int REPORT_COMMENT_MIN_LENGTH = 15;
    private long userId;
    private UsersApi usersApi;
    private MessagesApi messagesApi;
    private ReviewsApi reviewsApi;
    private TicketsApi ticketsApi;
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
    private TextView reviewsEmpty;
    private RecyclerView reviewsList;
    private ReviewsAdapter reviewsAdapter;
    private View interactionCard;
    private MaterialButton messageButton;
    private MaterialButton reviewButton;
    private MaterialButton reportButton;
    private String profileUsername;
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

        userId = getIntent().getLongExtra("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, R.string.profile_load_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApi();
        refreshAll();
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
        activeLots = findViewById(R.id.profile_active_lots);
        totalBids = findViewById(R.id.profile_total_bids);
        acceptedBids = findViewById(R.id.profile_accepted_bids);
        totalEarnings = findViewById(R.id.profile_total_earnings);
        totalSpent = findViewById(R.id.profile_total_spent);
        reviewsEmpty = findViewById(R.id.profile_reviews_empty);
        reviewsList = findViewById(R.id.profile_reviews_list);
        reviewsAdapter = new ReviewsAdapter();
        reviewsList.setLayoutManager(new LinearLayoutManager(this));
        reviewsList.setAdapter(reviewsAdapter);
        interactionCard = findViewById(R.id.profile_interaction_card);
        messageButton = findViewById(R.id.profile_action_message_button);
        reviewButton = findViewById(R.id.profile_action_review_button);
        reportButton = findViewById(R.id.profile_action_report_button);

        MaterialButton settingsButton = findViewById(R.id.profile_settings_button);
        MaterialButton logoutButton = findViewById(R.id.profile_logout_button);
        settingsButton.setVisibility(View.GONE);
        logoutButton.setVisibility(View.GONE);

        View bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav != null) {
            bottomNav.setVisibility(View.GONE);
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.profile_user_screen_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        setupInteractionSection();

        View securityCard = findViewById(R.id.profile_security_card);
        if (securityCard != null) {
            securityCard.setVisibility(View.GONE);
        }
        View myLotsCard = findViewById(R.id.profile_my_lots_card);
        if (myLotsCard != null) {
            myLotsCard.setVisibility(View.GONE);
        }
    }

    private void setupApi() {
        usersApi = ApiClient.get(this).create(UsersApi.class);
        messagesApi = ApiClient.get(this).create(MessagesApi.class);
        reviewsApi = ApiClient.get(this).create(ReviewsApi.class);
        ticketsApi = ApiClient.get(this).create(TicketsApi.class);
    }

    private void refreshAll() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        loadProfile();
        loadStats();
        loadReviews();
    }

    private void loadProfile() {
        progress.setVisibility(View.VISIBLE);
        usersApi.getUserProfile(userId).enqueue(new Callback<UsersApi.UserProfile>() {
            @Override
            public void onResponse(Call<UsersApi.UserProfile> call, Response<UsersApi.UserProfile> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    displayProfile(response.body());
                } else {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_load_error, Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<UsersApi.UserProfile> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(UserProfileActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void loadStats() {
        usersApi.getUserStats(userId).enqueue(new Callback<UsersApi.UserStats>() {
            @Override
            public void onResponse(Call<UsersApi.UserStats> call, Response<UsersApi.UserStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayStats(response.body());
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<UsersApi.UserStats> call, Throwable t) {
                // silently ignore for public profiles
                stopRefreshing();
            }
        });
    }

    private void loadReviews() {
        if (reviewsApi == null) return;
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
                // ignore
                stopRefreshing();
            }
        });
    }

    private void displayProfile(UsersApi.UserProfile profile) {
        username.setText(profile.username);
        profileUsername = profile.username;
        email.setText(profile.email);
        rating.setText(formatRating(profile.rating));
        totalSales.setText(getString(R.string.profile_sales_format, profile.totalSales));
        totalPurchases.setText(getString(R.string.profile_purchases_format, profile.totalPurchases));
        joinedAt.setText(getString(R.string.profile_joined_format, formatDate(profile.joinedAt)));

        if (getSupportActionBar() != null && !TextUtils.isEmpty(profile.username)) {
            getSupportActionBar().setTitle(profile.username);
        }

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

    private void setupInteractionSection() {
        boolean isSelf = session.getUserId() == userId;
        if (interactionCard != null) {
            interactionCard.setVisibility(isSelf ? View.GONE : View.VISIBLE);
        }
        if (isSelf) {
            return;
        }

        if (messageButton != null) {
            messageButton.setOnClickListener(v -> startChatWithUser());
        }
        if (reviewButton != null) {
            reviewButton.setOnClickListener(v -> showLeaveReviewDialog());
        }
        if (reportButton != null) {
            reportButton.setOnClickListener(v -> showReportDialog());
        }
    }

    private void startChatWithUser() {
        if (messagesApi == null) return;
        setInteractionEnabled(false);
        messagesApi.createDialog(session.getUserId(), userId).enqueue(new retrofit2.Callback<MessagesApi.DialogEntity>() {
            @Override
            public void onResponse(retrofit2.Call<MessagesApi.DialogEntity> call, retrofit2.Response<MessagesApi.DialogEntity> response) {
                setInteractionEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    MessagesApi.DialogEntity dialog = response.body();
                    Intent intent = new Intent(UserProfileActivity.this, ChatActivity.class);
                    intent.putExtra("dialog_id", dialog.id);
                    intent.putExtra("participant_username", profileUsername);
                    startActivity(intent);
                } else {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_action_message_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<MessagesApi.DialogEntity> call, Throwable t) {
                setInteractionEnabled(true);
                Toast.makeText(UserProfileActivity.this, R.string.profile_action_message_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLeaveReviewDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_leave_review, null, false);
        RatingBar ratingBar = dialogView.findViewById(R.id.review_rating_bar);
        TextInputEditText commentInput = dialogView.findViewById(R.id.review_comment_input);
        TextInputLayout commentLayout = dialogView.findViewById(R.id.review_comment_layout);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_review_dialog_title)
                .setView(dialogView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.profile_review_submit, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int rating = Math.round(ratingBar.getRating());
            String comment = commentInput.getText() == null ? "" : commentInput.getText().toString().trim();
            boolean hasError = false;
            if (rating < 1) {
                Toast.makeText(this, R.string.profile_review_rating_error, Toast.LENGTH_SHORT).show();
                hasError = true;
            }
            if (!ValidationUtils.hasMinLength(comment, REVIEW_COMMENT_MIN_LENGTH)) {
                if (commentLayout != null) {
                    commentLayout.setError(getString(R.string.profile_review_comment_error, REVIEW_COMMENT_MIN_LENGTH));
                }
                hasError = true;
            } else if (commentLayout != null) {
                commentLayout.setError(null);
            }
            if (hasError) {
                return;
            }
            sendReview(rating, comment);
            dialog.dismiss();
        }));
        dialog.show();
    }
    private void sendReview(int rating, String comment) {
        if (reviewsApi == null) return;
        setInteractionEnabled(false);
        ReviewsApi.CreateReviewRequest request = new ReviewsApi.CreateReviewRequest();
        request.rating = Math.max(1, Math.min(5, rating));
        request.comment = comment;
        reviewsApi.createReview(session.getUserId(), userId, request).enqueue(new retrofit2.Callback<ReviewsApi.ReviewEntity>() {
            @Override
            public void onResponse(retrofit2.Call<ReviewsApi.ReviewEntity> call, retrofit2.Response<ReviewsApi.ReviewEntity> response) {
                setInteractionEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_review_success, Toast.LENGTH_SHORT).show();
                    loadProfile();
                    loadReviews();
                } else {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_action_review_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<ReviewsApi.ReviewEntity> call, Throwable t) {
                setInteractionEnabled(true);
                Toast.makeText(UserProfileActivity.this, R.string.profile_action_review_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showReportDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_report_user, null, false);
        TextInputEditText commentInput = dialogView.findViewById(R.id.report_comment_input);
        TextInputLayout commentLayout = dialogView.findViewById(R.id.report_comment_layout);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_report_dialog_title)
                .setView(dialogView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.profile_report_submit, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String description = commentInput.getText() == null ? "" : commentInput.getText().toString().trim();
            if (!ValidationUtils.hasMinLength(description, REPORT_COMMENT_MIN_LENGTH)) {
                if (commentLayout != null) {
                    commentLayout.setError(getString(R.string.profile_report_comment_error, REPORT_COMMENT_MIN_LENGTH));
                }
                return;
            }
            if (commentLayout != null) {
                commentLayout.setError(null);
            }
            sendReport(description);
            dialog.dismiss();
        }));
        dialog.show();
    }
    private void sendReport(String description) {
        if (ticketsApi == null) return;
        setInteractionEnabled(false);
        TicketsApi.CreateTicketRequest request = new TicketsApi.CreateTicketRequest();
        request.type = "USER_REPORT";
        request.description = description;
        request.targetUserId = userId;
        ticketsApi.create(session.getUserId(), request).enqueue(new retrofit2.Callback<TicketsApi.TicketEntity>() {
            @Override
            public void onResponse(retrofit2.Call<TicketsApi.TicketEntity> call, retrofit2.Response<TicketsApi.TicketEntity> response) {
                setInteractionEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_report_success, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(UserProfileActivity.this, R.string.profile_action_report_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<TicketsApi.TicketEntity> call, Throwable t) {
                setInteractionEnabled(true);
                Toast.makeText(UserProfileActivity.this, R.string.profile_action_report_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setInteractionEnabled(boolean enabled) {
        if (messageButton != null) messageButton.setEnabled(enabled);
        if (reviewButton != null) reviewButton.setEnabled(enabled);
        if (reportButton != null) reportButton.setEnabled(enabled);
    }

    private void displayStats(UsersApi.UserStats stats) {
        activeLots.setText(getString(R.string.profile_active_lots_format, stats.activeLots));
        totalBids.setText(getString(R.string.profile_total_bids_format, stats.totalBids));
        acceptedBids.setText(getString(R.string.profile_accepted_bids_format, stats.acceptedBids));
        totalEarnings.setText(getString(R.string.profile_total_earnings_format, formatPrice(stats.totalEarnings)));
        totalSpent.setText(getString(R.string.profile_total_spent_format, formatPrice(stats.totalSpent)));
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
}

