package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.ShiftRegistration;
import com.zson.appnhom5_quancf.model.WorkSchedule;

import java.util.List;

public class ShiftRegistrationAdapter extends RecyclerView.Adapter<ShiftRegistrationAdapter.ViewHolder> {

    public interface OnRegistrationActionListener {
        void onApprove(ShiftRegistration registration);

        void onReject(ShiftRegistration registration);

        void onCancel(ShiftRegistration registration);
    }

    private final Context context;
    private List<ShiftRegistration> list;
    private final boolean isAdmin;
    private final OnRegistrationActionListener listener;

    public ShiftRegistrationAdapter(Context context, List<ShiftRegistration> list, boolean isAdmin, OnRegistrationActionListener listener) {
        this.context = context;
        this.list = list;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void updateList(List<ShiftRegistration> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shift_registration, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShiftRegistration reg = list.get(position);

        holder.tvRegStaffName.setText(reg.getStaffName() != null ? reg.getStaffName() : "Nhân viên");
        holder.tvRegDateAndShift.setText(reg.getWorkDate() + " • " + WorkSchedule.getShiftLabel(reg.getShiftCode()));
        holder.tvRegNote.setText("Ghi chú: " + (reg.getNote() != null ? reg.getNote() : "Không có"));

        String status = reg.getStatus() != null ? reg.getStatus() : "CHO_DUYET";
        switch (status) {
            case "DA_XEP_CA":
                holder.tvRegStatusBadge.setText("✔ Đã xếp ca");
                holder.tvRegStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
                ViewCompat.setBackgroundTintList(holder.tvRegStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_green_light)));
                break;
            case "TU_CHOI":
                holder.tvRegStatusBadge.setText("✖ Từ chối");
                holder.tvRegStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
                ViewCompat.setBackgroundTintList(holder.tvRegStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_bg)));
                break;
            case "CHO_DUYET":
            default:
                holder.tvRegStatusBadge.setText("⏳ Chờ duyệt");
                holder.tvRegStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
                ViewCompat.setBackgroundTintList(holder.tvRegStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
                break;
        }

        // Action Buttons Visibility
        boolean isPending = "CHO_DUYET".equalsIgnoreCase(status);

        if (isAdmin && isPending) {
            holder.layoutAdminRegActions.setVisibility(View.VISIBLE);
            holder.btnCancelReg.setVisibility(View.GONE);
        } else if (!isAdmin && isPending) {
            holder.layoutAdminRegActions.setVisibility(View.GONE);
            holder.btnCancelReg.setVisibility(View.VISIBLE);
        } else {
            holder.layoutAdminRegActions.setVisibility(View.GONE);
            holder.btnCancelReg.setVisibility(View.GONE);
        }

        holder.btnApproveReg.setOnClickListener(v -> {
            if (listener != null) listener.onApprove(reg);
        });

        holder.btnRejectReg.setOnClickListener(v -> {
            if (listener != null) listener.onReject(reg);
        });

        holder.btnCancelReg.setOnClickListener(v -> {
            if (listener != null) listener.onCancel(reg);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRegStaffName, tvRegDateAndShift, tvRegStatusBadge, tvRegNote;
        View layoutAdminRegActions;
        Button btnApproveReg, btnRejectReg, btnCancelReg;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRegStaffName = itemView.findViewById(R.id.tvRegStaffName);
            tvRegDateAndShift = itemView.findViewById(R.id.tvRegDateAndShift);
            tvRegStatusBadge = itemView.findViewById(R.id.tvRegStatusBadge);
            tvRegNote = itemView.findViewById(R.id.tvRegNote);

            layoutAdminRegActions = itemView.findViewById(R.id.layoutAdminRegActions);
            btnApproveReg = itemView.findViewById(R.id.btnApproveReg);
            btnRejectReg = itemView.findViewById(R.id.btnRejectReg);
            btnCancelReg = itemView.findViewById(R.id.btnCancelReg);
        }
    }
}
