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

public class DialogsAdapter extends RecyclerView.Adapter<DialogsAdapter.VH> {
    private final List<MessagesApi.DialogEntity> data = new ArrayList<>();
    private final long currentUserId;
    private OnDialogClickListener listener;

    public interface OnDialogClickListener {
        void onDialogClick(MessagesApi.DialogEntity dialog);
    }

    public DialogsAdapter(long currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setData(List<MessagesApi.DialogEntity> dialogs) {
        data.clear();
        if (dialogs != null) data.addAll(dialogs);
        notifyDataSetChanged();
    }

    public void setOnDialogClickListener(OnDialogClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dialog, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        MessagesApi.DialogEntity dialog = data.get(position);
        MessagesApi.UserSummary partner = resolvePartner(dialog);

        bindAvatar(h.avatar, partner);
        h.username.setText(partner != null && partner.username != null ? partner.username : h.itemView.getContext().getString(R.string.loading));
        if (partner != null) {
            View.OnClickListener userClick = v -> openProfile(v.getContext(), partner.id);
            h.username.setOnClickListener(userClick);
            if (h.avatar != null) {
                h.avatar.setOnClickListener(userClick);
            }
        } else {
            h.username.setOnClickListener(null);
            if (h.avatar != null) {
                h.avatar.setOnClickListener(null);
            }
        }

        if (dialog.lastMessage != null && !dialog.lastMessage.isEmpty()) {
            h.lastMessage.setText(dialog.lastMessage);
        } else {
            h.lastMessage.setText(R.string.loading);
        }

        if (dialog.lastMessageAt != null && dialog.lastMessageAt.length() >= 16) {
            h.time.setText(dialog.lastMessageAt.substring(11, 16));
        } else {
            h.time.setText("");
        }

        if (dialog.lotTitle != null && !dialog.lotTitle.isEmpty()) {
            h.lotTitle.setVisibility(View.VISIBLE);
            h.lotTitle.setText(dialog.lotTitle);
        } else {
            h.lotTitle.setVisibility(View.GONE);
        }

        if (dialog.unreadCount > 0) {
            h.unreadCount.setVisibility(View.VISIBLE);
            h.unreadCount.setText(String.valueOf(dialog.unreadCount));
        } else {
            h.unreadCount.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDialogClick(dialog);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private MessagesApi.UserSummary resolvePartner(MessagesApi.DialogEntity dialog) {
        if (dialog == null) return null;
        if (dialog.userA != null && dialog.userA.id != currentUserId) return dialog.userA;
        return dialog.userB;
    }

    private void bindAvatar(ImageView view, MessagesApi.UserSummary partner) {
        if (view == null) return;
        if (partner != null && partner.avatarData != null && !partner.avatarData.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(partner.avatarData, Base64.DEFAULT);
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

    static class VH extends RecyclerView.ViewHolder {
        TextView username, lastMessage, time, lotTitle, unreadCount;
        ImageView avatar;

        VH(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.dialog_username);
            lastMessage = itemView.findViewById(R.id.dialog_last_message);
            time = itemView.findViewById(R.id.dialog_time);
            lotTitle = itemView.findViewById(R.id.dialog_lot_title);
            unreadCount = itemView.findViewById(R.id.dialog_unread_count);
            avatar = itemView.findViewById(R.id.dialog_avatar);
        }
    }
}

