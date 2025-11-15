package com.stalstore.app.bids;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stalstore.app.R;
import com.stalstore.app.network.BidsApi;
import com.stalstore.app.profile.UserProfileActivity;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BidsAdapter extends RecyclerView.Adapter<BidsAdapter.VH> {
    private final List<BidsApi.BidEntity> data = new ArrayList<>();
    private OnBidActionListener listener;
    private boolean isSeller = false; // Whether current user is the seller

    public interface OnBidActionListener {
        void onAcceptBid(BidsApi.BidEntity bid);
        void onRejectBid(BidsApi.BidEntity bid);
    }

    public void setData(List<BidsApi.BidEntity> bids) {
        data.clear();
        if (bids != null) data.addAll(bids);
        notifyDataSetChanged();
    }

    public void setSellerMode(boolean isSeller) {
        this.isSeller = isSeller;
        notifyDataSetChanged();
    }

    public void setOnBidActionListener(OnBidActionListener listener) {
        this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bid, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        BidsApi.BidEntity bid = data.get(position);
        h.bidder.setText(bid.bidderUsername);
        h.amount.setText(formatPrice(bid.amount));
        h.status.setText(getStatusText(bid.status));
        h.date.setText(formatDate(bid.createdAt));
        if (bid.bidderId > 0) {
            h.bidder.setOnClickListener(v -> openProfile(v.getContext(), bid.bidderId));
        } else {
            h.bidder.setOnClickListener(null);
        }

        // Show action buttons only for seller and active bids
        if (isSeller && "ACTIVE".equals(bid.status)) {
            h.acceptBtn.setVisibility(View.VISIBLE);
            h.rejectBtn.setVisibility(View.VISIBLE);
            
            h.acceptBtn.setOnClickListener(v -> {
                if (listener != null) listener.onAcceptBid(bid);
            });
            
            h.rejectBtn.setOnClickListener(v -> {
                if (listener != null) listener.onRejectBid(bid);
            });
        } else {
            h.acceptBtn.setVisibility(View.GONE);
            h.rejectBtn.setVisibility(View.GONE);
        }
    }

    @Override public int getItemCount() { return data.size(); }

    private String formatPrice(double price) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));
        return formatter.format(price);
    }

    private String getStatusText(String status) {
        switch (status) {
            case "ACTIVE": return "Активна";
            case "ACCEPTED": return "Принята";
            case "REJECTED": return "Отклонена";
            case "EXPIRED": return "Истекла";
            default: return status;
        }
    }

    private String formatDate(String date) {
        if (date == null || date.isEmpty()) return "";
        try {
            // Simple date formatting - you might want to use proper date parsing
            return date.substring(0, Math.min(16, date.length()));
        } catch (Exception e) {
            return date;
        }
    }

    private void openProfile(Context context, long userId) {
        if (userId <= 0) return;
        Intent intent = new Intent(context, UserProfileActivity.class);
        intent.putExtra("user_id", userId);
        context.startActivity(intent);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView bidder, amount, status, date;
        Button acceptBtn, rejectBtn;
        
        VH(@NonNull View itemView) {
            super(itemView);
            bidder = itemView.findViewById(R.id.bid_bidder);
            amount = itemView.findViewById(R.id.bid_amount);
            status = itemView.findViewById(R.id.bid_status);
            date = itemView.findViewById(R.id.bid_date);
            acceptBtn = itemView.findViewById(R.id.bid_accept_btn);
            rejectBtn = itemView.findViewById(R.id.bid_reject_btn);
        }
    }
}


