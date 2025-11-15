package com.stalstore.app.items;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stalstore.app.R;
import com.stalstore.app.network.LotsApi;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LotsAdapter extends RecyclerView.Adapter<LotsAdapter.VH> {
    private final List<LotsApi.LotEntity> data = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));

    public void setData(List<LotsApi.LotEntity> lots) {
        data.clear();
        if (lots != null) {
            data.addAll(lots);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lot, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        LotsApi.LotEntity lot = data.get(position);
        h.title.setText(lot.title);

        String sellerName = (lot.sellerUsername == null || lot.sellerUsername.isEmpty())
                ? h.itemView.getContext().getString(R.string.lot_unknown_seller)
                : lot.sellerUsername;
        h.seller.setText(h.itemView.getContext().getString(R.string.lot_seller_format, sellerName));

        double priceValue = lot.price == null ? 0 : lot.price;
        h.price.setText(currencyFormat.format(priceValue));

        if (lot.maxBidAmount != null && lot.maxBidAmount > 0) {
            h.highestBid.setVisibility(View.VISIBLE);
            h.highestBid.setText(h.itemView.getContext().getString(
                    R.string.lot_highest_bid_format,
                    currencyFormat.format(lot.maxBidAmount)
            ));
        } else {
            h.highestBid.setVisibility(View.GONE);
        }
        h.status.setText(getStatusText(lot.status));

        if (lot.imageData != null && !lot.imageData.isEmpty()) {
            try {
                byte[] imageBytes = Base64.decode(lot.imageData, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                h.image.setImageBitmap(bitmap);
            } catch (Exception e) {
                h.image.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            h.image.setImageResource(R.drawable.ic_launcher_foreground);
        }

        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), LotDetailActivity.class);
            intent.putExtra("lot_id", lot.id);
            v.getContext().startActivity(intent);
        });

        h.seller.setOnClickListener(v -> {
            if (lot.sellerId == null) return;
            Intent intent = new Intent(v.getContext(), com.stalstore.app.profile.UserProfileActivity.class);
            intent.putExtra("user_id", lot.sellerId);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        if (status == null) return "";
        switch (status) {
            case "ACTIVE":
                return "Активен";
            case "RESERVED":
                return "Зарезервирован";
            case "SOLD":
                return "Продан";
            case "CANCELLED":
                return "Отменён";
            default:
                return status;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView seller;
        final TextView price;
        final TextView highestBid;
        final TextView status;
        final ImageView image;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.lot_title);
            seller = itemView.findViewById(R.id.lot_seller);
            price = itemView.findViewById(R.id.lot_price);
            highestBid = itemView.findViewById(R.id.lot_highest_bid);
            status = itemView.findViewById(R.id.lot_status);
            image = itemView.findViewById(R.id.lot_image);
        }
    }
}
