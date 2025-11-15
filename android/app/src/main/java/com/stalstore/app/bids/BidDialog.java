package com.stalstore.app.bids;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.stalstore.app.R;
import com.google.android.material.textfield.TextInputLayout;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.BidsApi;
import com.stalstore.app.util.ValidationUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BidDialog extends DialogFragment {
    private static final int MESSAGE_MAX_LENGTH = 200;
    private long lotId;
    private double currentPrice;
    private BidsApi bidsApi;
    private OnBidCreatedListener listener;

    public interface OnBidCreatedListener {
        void onBidCreated();
    }

    public static BidDialog newInstance(long lotId, double currentPrice) {
        BidDialog dialog = new BidDialog();
        Bundle args = new Bundle();
        args.putLong("lot_id", lotId);
        args.putDouble("current_price", currentPrice);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            lotId = getArguments().getLong("lot_id");
            currentPrice = getArguments().getDouble("current_price");
        }
        bidsApi = ApiClient.get(requireContext()).create(BidsApi.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_bid, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView currentPriceText = view.findViewById(R.id.bid_dialog_current_price);
        EditText amountInput = view.findViewById(R.id.bid_dialog_amount);
        EditText messageInput = view.findViewById(R.id.bid_dialog_message);
        TextInputLayout amountLayout = view.findViewById(R.id.bid_amount_layout);
        TextInputLayout messageLayout = view.findViewById(R.id.bid_message_layout);
        Button submitBtn = view.findViewById(R.id.bid_dialog_submit);
        Button cancelBtn = view.findViewById(R.id.bid_dialog_cancel);

        currentPriceText.setText(getString(R.string.bid_dialog_current_price_format, formatPrice(currentPrice)));
        amountInput.setText(String.valueOf(currentPrice + 100));

        submitBtn.setOnClickListener(v -> {
            String amountText = amountInput.getText() != null ? amountInput.getText().toString().trim() : "";
            String message = messageInput.getText() != null ? messageInput.getText().toString().trim() : "";

            if (amountLayout != null) amountLayout.setError(null);
            if (messageLayout != null) messageLayout.setError(null);

            boolean hasError = false;
            double amount = 0;
            if (TextUtils.isEmpty(amountText)) {
                if (amountLayout != null) {
                    amountLayout.setError(getString(R.string.bid_amount_required));
                }
                hasError = true;
            } else {
                try {
                    amount = Double.parseDouble(amountText);
                    if (amount <= currentPrice) {
                        if (amountLayout != null) {
                            amountLayout.setError(getString(R.string.bid_amount_too_low));
                        }
                        hasError = true;
                    }
                } catch (NumberFormatException e) {
                    if (amountLayout != null) {
                        amountLayout.setError(getString(R.string.bid_amount_invalid));
                    }
                    hasError = true;
                }
            }

            if (!TextUtils.isEmpty(message) && !ValidationUtils.hasMaxLength(message, MESSAGE_MAX_LENGTH)) {
                if (messageLayout != null) {
                    messageLayout.setError(getString(R.string.bid_message_length_error, MESSAGE_MAX_LENGTH));
                }
                hasError = true;
            }

            if (hasError) {
                return;
            }

            submitBid(amount, message);
        });

        cancelBtn.setOnClickListener(v -> dismiss());
    }
    private void submitBid(double amount, String message) {
        BidsApi.CreateBidRequest request = new BidsApi.CreateBidRequest();
        request.amount = amount;
        request.message = message;

        bidsApi.createBid(lotId, request).enqueue(new Callback<BidsApi.BidEntity>() {
            @Override
            public void onResponse(Call<BidsApi.BidEntity> call, Response<BidsApi.BidEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), "Ставка успешно размещена", Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onBidCreated();
                    }
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Ошибка размещения ставки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BidsApi.BidEntity> call, Throwable t) {
                Toast.makeText(getContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatPrice(double price) {
        return String.format("%.0f ₽", price);
    }

    public void setOnBidCreatedListener(OnBidCreatedListener listener) {
        this.listener = listener;
    }
}


