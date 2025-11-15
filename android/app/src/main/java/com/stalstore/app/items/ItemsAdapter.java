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
import com.stalstore.app.network.ItemsApi;

import java.util.ArrayList;
import java.util.List;

public class ItemsAdapter extends RecyclerView.Adapter<ItemsAdapter.VH> {
    private final List<ItemsApi.ItemEntity> data = new ArrayList<>();

    public void setData(List<ItemsApi.ItemEntity> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ItemsApi.ItemEntity it = data.get(position);
        h.title.setText(it.name);
        h.sub.setText(it.category + " / " + it.rarity);

        if (h.icon != null) {
            boolean applied = false;
            String payload = firstNonEmpty(it.imageThumb, it.imageMedium);
            if (payload != null) {
                Bitmap bmp = decodeImage(payload);
                if (bmp != null) {
                    h.icon.setImageBitmap(bmp);
                    applied = true;
                }
            }
            if (!applied) {
                h.icon.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }

        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ItemDetailActivity.class);
            intent.putExtra("item_id", it.id);
            intent.putExtra("item_name", it.name);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title;
        TextView sub;
        ImageView icon;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.item_title);
            sub = itemView.findViewById(R.id.item_sub);
            icon = itemView.findViewById(R.id.item_icon);
        }
    }

    private String firstNonEmpty(String a, String b) {
        if (a != null && !a.isEmpty()) return a;
        if (b != null && !b.isEmpty()) return b;
        return null;
    }

    private Bitmap decodeImage(String payload) {
        try {
            byte[] bytes = Base64.decode(payload, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }
}
