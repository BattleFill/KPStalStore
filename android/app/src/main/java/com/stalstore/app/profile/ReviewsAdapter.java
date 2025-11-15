package com.stalstore.app.profile;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stalstore.app.R;
import com.stalstore.app.network.ReviewsApi;

import java.util.ArrayList;
import java.util.List;

public class ReviewsAdapter extends RecyclerView.Adapter<ReviewsAdapter.VH> {
    private final List<ReviewsApi.ReviewEntity> data = new ArrayList<>();

    public void setData(List<ReviewsApi.ReviewEntity> reviews) {
        data.clear();
        if (reviews != null) {
            data.addAll(reviews);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ReviewsApi.ReviewEntity review = data.get(position);
        holder.rating.setText(holder.itemView.getContext().getString(
                R.string.profile_review_rating_value,
                (double) review.rating
        ));
        holder.author.setText(review.author != null && review.author.username != null
                ? review.author.username
                : holder.itemView.getContext().getString(R.string.loading));
        if (review.comment != null && !review.comment.trim().isEmpty()) {
            holder.comment.setVisibility(View.VISIBLE);
            holder.comment.setText(review.comment.trim());
        } else {
            holder.comment.setVisibility(View.GONE);
        }
        holder.date.setText(formatDate(review.createdAt));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String formatDate(String createdAt) {
        if (createdAt == null || createdAt.isEmpty()) return "";
        try {
            return createdAt.substring(0, Math.min(16, createdAt.length()));
        } catch (Exception e) {
            return createdAt;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView rating;
        final TextView author;
        final TextView comment;
        final TextView date;

        VH(@NonNull View itemView) {
            super(itemView);
            rating = itemView.findViewById(R.id.review_rating);
            author = itemView.findViewById(R.id.review_author);
            comment = itemView.findViewById(R.id.review_comment);
            date = itemView.findViewById(R.id.review_date);
        }
    }
}
