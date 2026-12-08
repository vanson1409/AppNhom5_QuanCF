package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.User;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    private final Context context;
    private List<User> userList;
    private final OnUserClickListener listener;

    public UserAdapter(Context context, List<User> userList, OnUserClickListener listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    public void updateList(List<User> newList) {
        this.userList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvUserFullName.setText(user.getFullName());
        holder.tvUserUsername.setText("@" + user.getUsername());
        holder.tvUserRoleBadge.setText(user.getRole());

        if (user.isActive()) {
            holder.tvUserActiveStatus.setText("Đang hoạt động");
            holder.tvUserActiveStatus.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
        } else {
            holder.tvUserActiveStatus.setText("Đã bị khóa");
            holder.tvUserActiveStatus.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            holder.tvUserAvatar.setText("👑");
        } else if ("STAFF".equalsIgnoreCase(user.getRole())) {
            holder.tvUserAvatar.setText("☕");
        } else {
            holder.tvUserAvatar.setText("👤");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUserClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserAvatar, tvUserFullName, tvUserRoleBadge, tvUserUsername, tvUserActiveStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserAvatar = itemView.findViewById(R.id.tvUserAvatar);
            tvUserFullName = itemView.findViewById(R.id.tvUserFullName);
            tvUserRoleBadge = itemView.findViewById(R.id.tvUserRoleBadge);
            tvUserUsername = itemView.findViewById(R.id.tvUserUsername);
            tvUserActiveStatus = itemView.findViewById(R.id.tvUserActiveStatus);
        }
    }
}
