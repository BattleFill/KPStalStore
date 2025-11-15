package com.stalstore.app.profile;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.stalstore.app.R;
import com.stalstore.app.network.LotsApi;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyLotsAdapter extends RecyclerView.Adapter<MyLotsAdapter.VH> {

    public interface OnLotActionListener {
        void onOpenDetails(LotsApi.LotEntity lot);
        void onReserve(LotsApi.LotEntity lot);
        void onMarkSold(LotsApi.LotEntity lot);
        void onCancel(LotsApi.LotEntity lot);
    }

    private final List<LotsApi.LotEntity> data = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("ru", "RU"));
    private OnLotActionListener listener;

    public void setData(List<LotsApi.LotEntity> lots) {
        data.clear();
        if (lots != null) {
            data.addAll(lots);
        }
        notifyDataSetChanged();
    }

    public void setListener(OnLotActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_lot, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        LotsApi.LotEntity lot = data.get(position);
        holder.title.setText(lot.title);
        double priceValue = lot.price == null ? 0 : lot.price;
        holder.price.setText(currencyFormat.format(priceValue));
        if (lot.maxBidAmount != null && lot.maxBidAmount > 0) {
            holder.highestBid.setVisibility(View.VISIBLE);
            holder.highestBid.setText(holder.itemView.getContext().getString(
                    R.string.lot_highest_bid_format,
                    currencyFormat.format(lot.maxBidAmount)
            ));
        } else {
            holder.highestBid.setVisibility(View.GONE);
        }
        holder.status.setText(getStatusText(holder.itemView, lot.status));

        if (!TextUtils.isEmpty(lot.imageData)) {
            try {
                byte[] bytes = Base64.decode(lot.imageData, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                holder.image.setImageBitmap(bitmap);
            } catch (Exception e) {
                holder.image.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_foreground);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOpenDetails(lot);
        });

        bindActions(holder, lot);
    }

    private void bindActions(VH holder, LotsApi.LotEntity lot) {
        holder.reserveBtn.setVisibility(View.GONE);
        holder.soldBtn.setVisibility(View.GONE);
        holder.cancelBtn.setVisibility(View.GONE);

        if ("ACTIVE".equalsIgnoreCase(lot.status)) {
            holder.reserveBtn.setVisibility(View.VISIBLE);
            holder.cancelBtn.setVisibility(View.VISIBLE);
            holder.soldBtn.setVisibility(View.VISIBLE);
        } else if ("RESERVED".equalsIgnoreCase(lot.status)) {
            holder.soldBtn.setVisibility(View.VISIBLE);
            holder.cancelBtn.setVisibility(View.VISIBLE);
        }

        holder.reserveBtn.setOnClickListener(v -> {
            if (listener != null) listener.onReserve(lot);
        });
        holder.soldBtn.setOnClickListener(v -> {
            if (listener != null) listener.onMarkSold(lot);
        });
        holder.cancelBtn.setOnClickListener(v -> {
            if (listener != null) listener.onCancel(lot);
        });
    }

    private String getStatusText(View view, String status) {
        if (status == null) return "";
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return view.getContext().getString(R.string.lot_status_active);
        } else if ("RESERVED".equalsIgnoreCase(status)) {
            return view.getContext().getString(R.string.lot_status_reserved);
        } else if ("SOLD".equalsIgnoreCase(status)) {
            return view.getContext().getString(R.string.lot_status_sold);
        } else if ("CANCELLED".equalsIgnoreCase(status)) {
            return view.getContext().getString(R.string.lot_status_cancelled);
        }
        return status;
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView title;
        final TextView price;
        final TextView highestBid;
        final TextView status;
        final MaterialButton reserveBtn;
        final MaterialButton soldBtn;
        final MaterialButton cancelBtn;

        VH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.my_lot_image);
            title = itemView.findViewById(R.id.my_lot_title);
            price = itemView.findViewById(R.id.my_lot_price);
            highestBid = itemView.findViewById(R.id.my_lot_highest_bid);
            status = itemView.findViewById(R.id.my_lot_status);
            reserveBtn = itemView.findViewById(R.id.my_lot_reserve_btn);
            soldBtn = itemView.findViewById(R.id.my_lot_sold_btn);
            cancelBtn = itemView.findViewById(R.id.my_lot_cancel_btn);
        }
    }
}
