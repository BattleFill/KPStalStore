package com.stalstore.app.items;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.stalstore.app.bids.BidDialog;
import com.stalstore.app.bids.BidsAdapter;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.BidsApi;
import com.stalstore.app.network.LotsApi;
import com.stalstore.app.network.MessagesApi;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LotDetailActivity extends AppCompatActivity implements BidsAdapter.OnBidActionListener {
    private long lotId;
    private LotsApi lotsApi;
    private BidsApi bidsApi;
    private MessagesApi messagesApi;
    private SessionManager session;
    private LotsApi.LotEntity lot;

    private ImageView imageView;
    private TextView titleView;
    private TextView sellerView;
    private TextView priceView;
    private TextView maxBidView;
    private TextView statusView;
    private TextView descriptionView;
    private TextView bidsTitleView;
    private Button buyButton;
    private Button bidButton;
    private ProgressBar bidsProgress;
    private RecyclerView bidsList;
    private BidsAdapter bidsAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;

    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lot_detail);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        lotId = getIntent().getLongExtra("lot_id", -1);
        if (lotId == -1) {
            Toast.makeText(this, R.string.lot_error_missing_id, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApis();
        refreshAll();
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.lot_detail_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::refreshAll);
        }
        imageView = findViewById(R.id.lot_detail_image);
        titleView = findViewById(R.id.lot_detail_title);
        sellerView = findViewById(R.id.lot_detail_seller);
        priceView = findViewById(R.id.lot_detail_price);
        maxBidView = findViewById(R.id.lot_detail_max_bid);
        statusView = findViewById(R.id.lot_detail_status);
        descriptionView = findViewById(R.id.lot_detail_description);
        buyButton = findViewById(R.id.lot_detail_buy_btn);
        bidButton = findViewById(R.id.lot_detail_bid_btn);
        bidsTitleView = findViewById(R.id.lot_detail_bids_title);
        bidsProgress = findViewById(R.id.lot_detail_bids_progress);
        bidsList = findViewById(R.id.lot_detail_bids_list);

        bidsAdapter = new BidsAdapter();
        bidsAdapter.setOnBidActionListener(this);
        bidsList.setLayoutManager(new LinearLayoutManager(this));
        bidsList.setAdapter(bidsAdapter);

        buyButton.setOnClickListener(v -> startChatWithSeller());
        bidButton.setOnClickListener(v -> {
            if (lot == null) return;
            double startPrice = lot.price == null ? 0 : lot.price;
            double currentMaxBid = lot.maxBidAmount == null ? 0 : lot.maxBidAmount;
            double baseline = Math.max(startPrice, currentMaxBid);
            BidDialog dialog = BidDialog.newInstance(lotId, baseline);
            dialog.setOnBidCreatedListener(this::refreshAfterBid);
            dialog.show(getSupportFragmentManager(), "bid_dialog");
        });
    }

    private void setupApis() {
        lotsApi = ApiClient.get(this).create(LotsApi.class);
        bidsApi = ApiClient.get(this).create(BidsApi.class);
        messagesApi = ApiClient.get(this).create(MessagesApi.class);
    }

    private void refreshAll() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        loadLotDetails();
    }

    private void loadLotDetails() {
        lotsApi.getById(lotId).enqueue(new Callback<LotsApi.LotEntity>() {
            @Override
            public void onResponse(Call<LotsApi.LotEntity> call, Response<LotsApi.LotEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    lot = response.body();
                    displayLotDetails();
                    loadBids();
                } else {
                    Toast.makeText(LotDetailActivity.this, R.string.lot_error_load, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LotsApi.LotEntity> call, Throwable t) {
                Toast.makeText(LotDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void displayLotDetails() {
        if (lot == null) return;

        titleView.setText(lot.title);
        String sellerName = TextUtils.isEmpty(lot.sellerUsername)
                ? getString(R.string.lot_unknown_seller)
                : lot.sellerUsername;
        sellerView.setText(getString(R.string.lot_seller_format, sellerName));

        double priceValue = lot.price == null ? 0 : lot.price;
        priceView.setText(formatPrice(priceValue));

        if (lot.maxBidAmount != null && lot.maxBidAmount > 0) {
            maxBidView.setVisibility(View.VISIBLE);
            maxBidView.setText(getString(R.string.lot_highest_bid_format, formatPrice(lot.maxBidAmount)));
        } else {
            maxBidView.setVisibility(View.GONE);
        }
        statusView.setText(getStatusText(lot.status));
        descriptionView.setText(lot.description);

        if (!TextUtils.isEmpty(lot.imageData)) {
            try {
                byte[] bytes = Base64.decode(lot.imageData, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                imageView.setImageBitmap(bitmap);
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            imageView.setImageResource(R.drawable.ic_launcher_foreground);
        }

        boolean isActive = "ACTIVE".equals(lot.status);
        buyButton.setVisibility(isActive ? View.VISIBLE : View.GONE);
        bidButton.setVisibility(isActive ? View.VISIBLE : View.GONE);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(lot.title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadBids() {
        bidsProgress.setVisibility(View.VISIBLE);
        bidsApi.getBidsByLot(lotId, 0, 20).enqueue(new Callback<BidsApi.Page<BidsApi.BidEntity>>() {
            @Override
            public void onResponse(Call<BidsApi.Page<BidsApi.BidEntity>> call, Response<BidsApi.Page<BidsApi.BidEntity>> response) {
                bidsProgress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<BidsApi.BidEntity> content = response.body().content;
                    bidsAdapter.setData(content);
                    boolean isSeller = lot != null && lot.sellerId != null && lot.sellerId == session.getUserId();
                    bidsAdapter.setSellerMode(isSeller);

                    if (content == null || content.isEmpty()) {
                        bidsTitleView.setText(R.string.lot_bids_empty);
                    } else {
                        bidsTitleView.setText(getString(R.string.lot_bids_title_with_count, content.size()));
                    }
                } else {
                    bidsTitleView.setText(R.string.lot_bids_error);
                    Toast.makeText(LotDetailActivity.this, R.string.lot_bids_error, Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<BidsApi.Page<BidsApi.BidEntity>> call, Throwable t) {
                bidsProgress.setVisibility(View.GONE);
                bidsTitleView.setText(R.string.lot_bids_error);
                Toast.makeText(LotDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void startChatWithSeller() {
        if (lot == null || lot.sellerId == null) return;
        long currentUserId = session.getUserId();
        if (currentUserId <= 0) {
            Toast.makeText(this, R.string.auth_required, Toast.LENGTH_SHORT).show();
            return;
        }

        messagesApi.createDialog(currentUserId, lot.sellerId).enqueue(new Callback<MessagesApi.DialogEntity>() {
            @Override
            public void onResponse(Call<MessagesApi.DialogEntity> call, Response<MessagesApi.DialogEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Intent intent = new Intent(LotDetailActivity.this, com.stalstore.app.chat.ChatActivity.class);
                    intent.putExtra("dialog_id", response.body().id);
                    intent.putExtra("participant_username", lot.sellerUsername);
                    startActivity(intent);
                } else {
                    Toast.makeText(LotDetailActivity.this, R.string.chat_create_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessagesApi.DialogEntity> call, Throwable t) {
                Toast.makeText(LotDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshAfterBid() {
        loadLotDetails();
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "ACTIVE":
                return getString(R.string.lot_status_active);
            case "RESERVED":
                return getString(R.string.lot_status_reserved);
            case "SOLD":
                return getString(R.string.lot_status_sold);
            case "CANCELLED":
                return getString(R.string.lot_status_cancelled);
            default:
                return status;
        }
    }

    private String formatPrice(double price) {
        return currencyFormat.format(price);
    }

    private void stopRefreshing() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    @Override
    public void onAcceptBid(BidsApi.BidEntity bid) {
        bidsApi.acceptBid(bid.id).enqueue(new Callback<BidsApi.BidEntity>() {
            @Override
            public void onResponse(Call<BidsApi.BidEntity> call, Response<BidsApi.BidEntity> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(LotDetailActivity.this, R.string.bid_accept_success, Toast.LENGTH_SHORT).show();
                    loadLotDetails();
                } else {
                    Toast.makeText(LotDetailActivity.this, R.string.bid_accept_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BidsApi.BidEntity> call, Throwable t) {
                Toast.makeText(LotDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRejectBid(BidsApi.BidEntity bid) {
        bidsApi.rejectBid(bid.id).enqueue(new Callback<BidsApi.BidEntity>() {
            @Override
            public void onResponse(Call<BidsApi.BidEntity> call, Response<BidsApi.BidEntity> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(LotDetailActivity.this, R.string.bid_reject_success, Toast.LENGTH_SHORT).show();
                    loadBids();
                } else {
                    Toast.makeText(LotDetailActivity.this, R.string.bid_reject_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BidsApi.BidEntity> call, Throwable t) {
                Toast.makeText(LotDetailActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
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
}
