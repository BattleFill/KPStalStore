package com.stalstore.app.chat;

import android.content.Context;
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
import com.stalstore.app.network.MessagesApi;
import com.stalstore.app.profile.UserProfileActivity;

import java.util.ArrayList;
import java.util.List;

public class MessagesAdapter extends RecyclerView.Adapter<MessagesAdapter.VH> {
    private final List<MessagesApi.MessageEntity> data = new ArrayList<>();
    private final long currentUserId;

    public MessagesAdapter(long currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setData(List<MessagesApi.MessageEntity> messages) {
        data.clear();
        if (messages != null) data.addAll(messages);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        MessagesApi.MessageEntity message = data.get(position);
        long senderId = message.sender != null ? message.sender.id : -1;
        return senderId == currentUserId ? 1 : 0;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = viewType == 1 ? R.layout.item_message_sent : R.layout.item_message_received;
        View v = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        MessagesApi.MessageEntity message = data.get(position);

        if (message.body != null && !message.body.isEmpty()) {
            h.content.setVisibility(View.VISIBLE);
            h.content.setText(message.body);
        } else {
            h.content.setVisibility(View.GONE);
        }

        if (message.imageData != null && !message.imageData.isEmpty()) {
            h.image.setVisibility(View.VISIBLE);
            try {
                byte[] imageBytes = Base64.decode(message.imageData, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                h.image.setImageBitmap(bitmap);
            } catch (Exception e) {
                h.image.setVisibility(View.GONE);
            }
        } else {
            h.image.setVisibility(View.GONE);
        }

        h.time.setText(formatTime(message.createdAt));

        long senderId = message.sender != null ? message.sender.id : -1;
        if (senderId != currentUserId) {
            h.senderName.setVisibility(View.VISIBLE);
            h.senderName.setText(message.sender != null ? message.sender.username : "");
            if (h.avatar != null) {
                h.avatar.setVisibility(View.VISIBLE);
                bindAvatar(h.avatar, message.sender != null ? message.sender.avatarData : null);
            }
            View.OnClickListener userClick = message.sender != null
                    ? v -> openProfile(v.getContext(), message.sender.id)
                    : null;
            h.senderName.setOnClickListener(userClick);
            if (h.avatar != null) {
                h.avatar.setOnClickListener(userClick);
            }
        } else {
            h.senderName.setVisibility(View.GONE);
            if (h.avatar != null) {
                h.avatar.setVisibility(View.GONE);
                h.avatar.setOnClickListener(null);
            }
            h.senderName.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty()) return "";
        try {
            return time.substring(11, 16);
        } catch (Exception e) {
            return time;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView content, time, senderName;
        ImageView image, avatar;

        VH(@NonNull View itemView) {
            super(itemView);
            content = itemView.findViewById(R.id.message_content);
            time = itemView.findViewById(R.id.message_time);
            senderName = itemView.findViewById(R.id.message_sender_name);
            image = itemView.findViewById(R.id.message_image);
            avatar = itemView.findViewById(R.id.message_avatar);
        }
    }

    private void bindAvatar(ImageView view, String data) {
        if (view == null) return;
        if (data != null && !data.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(data, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                view.setImageBitmap(bitmap);
                return;
            } catch (Exception ignored) {}
        }
        view.setImageResource(R.drawable.ic_launcher_foreground);
    }

    private void openProfile(Context context, long userId) {
        if (userId <= 0) return;
        Intent intent = new Intent(context, UserProfileActivity.class);
        intent.putExtra("user_id", userId);
        context.startActivity(intent);
    }
}

