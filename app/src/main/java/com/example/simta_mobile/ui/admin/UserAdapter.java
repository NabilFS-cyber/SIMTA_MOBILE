package com.example.simta_mobile.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.content.ContextCompat;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.LoginResponse.UserData;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<UserData> userList = new ArrayList<>();
    private String currentUserId;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onEdit(UserData user);
        void onResetPassword(UserData user);
        void onResetData(UserData user);
    }

    public UserAdapter(String currentUserId, OnUserClickListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setUsers(List<UserData> users) {
        this.userList = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserData user = userList.get(position);
        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvNimNip.setText("NIM/NIP: " + (user.getNimNip() != null && !user.getNimNip().isEmpty() ? user.getNimNip() : "-"));

        String role = user.getRole();
        holder.tvRole.setText(role != null ? role.toUpperCase() : "UNKNOWN");
        
        // Badge color based on role
        int badgeColor = R.color.gray_500;
        if ("admin".equalsIgnoreCase(role)) badgeColor = R.color.danger;
        else if ("dsn".equalsIgnoreCase(role)) badgeColor = R.color.info;
        else if ("mhs".equalsIgnoreCase(role)) badgeColor = R.color.emerald_600;
        else if ("kaprodi".equalsIgnoreCase(role)) badgeColor = R.color.warning;
        else if ("koor".equalsIgnoreCase(role)) badgeColor = R.color.emerald_700;

        holder.tvRole.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), badgeColor));

        // Prevent suicide (deleting own account)
        if (user.getId() != null && user.getId().equals(currentUserId)) {
            holder.btnResetPassword.setVisibility(View.GONE);
            holder.btnResetData.setVisibility(View.GONE);
        } else {
            holder.btnResetPassword.setVisibility(View.VISIBLE);
            if ("mhs".equalsIgnoreCase(role)) {
                holder.btnResetData.setVisibility(View.VISIBLE);
            } else {
                holder.btnResetData.setVisibility(View.GONE);
            }
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(user));
        holder.btnResetPassword.setOnClickListener(v -> listener.onResetPassword(user));
        holder.btnResetData.setOnClickListener(v -> listener.onResetData(user));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvNimNip, tvRole;
        MaterialButton btnEdit, btnResetPassword, btnResetData;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvNimNip = itemView.findViewById(R.id.tvNimNip);
            tvRole = itemView.findViewById(R.id.tvRole);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnResetPassword = itemView.findViewById(R.id.btnResetPassword);
            btnResetData = itemView.findViewById(R.id.btnResetData);
        }
    }
}
