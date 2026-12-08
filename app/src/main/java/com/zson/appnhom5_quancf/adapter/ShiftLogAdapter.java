package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.ShiftLog;
import com.zson.appnhom5_quancf.model.WorkSchedule;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;
import java.util.Locale;

public class ShiftLogAdapter extends RecyclerView.Adapter<ShiftLogAdapter.ViewHolder> {

    private final Context context;
    private List<ShiftLog> list;

    public ShiftLogAdapter(Context context, List<ShiftLog> list) {
        this.context = context;
        this.list = list;
    }

    public void updateList(List<ShiftLog> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shift_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShiftLog log = list.get(position);

        holder.tvLogStaffName.setText(log.getStaffName() != null ? log.getStaffName() : "Nhân viên");

        String timeStr = log.getWorkDate() + " (" +
                (log.getCheckInTime() != null && log.getCheckInTime().length() >= 16 ? log.getCheckInTime().substring(11, 16) : "") +
                " -> " +
                (log.getCheckOutTime() != null && log.getCheckOutTime().length() >= 16 ? log.getCheckOutTime().substring(11, 16) : "Đang trực") +
                " | " + String.format(Locale.getDefault(), "%.1fh", log.getWorkHours()) + ")";
        holder.tvLogShiftAndTime.setText(WorkSchedule.getShiftLabel(log.getShiftCode()) + " • " + timeStr);

        // Attendance Badge
        if ("DI_TRE".equalsIgnoreCase(log.getAttendanceStatus())) {
            holder.tvLogAttBadge.setText("⚠️ Đi trễ " + log.getLateMinutes() + "p");
            holder.tvLogAttBadge.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
            ViewCompat.setBackgroundTintList(holder.tvLogAttBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_bg)));
        } else {
            holder.tvLogAttBadge.setText("✔ Đúng giờ");
            holder.tvLogAttBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
            ViewCompat.setBackgroundTintList(holder.tvLogAttBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_green_light)));
        }

        boolean isPhaChe = log.getNote() != null && log.getNote().contains("[PHA_CHE]");

        if (isPhaChe) {
            holder.tvLogCashDetails.setText("☕ Vị trí Pha chế (Không giữ két)");
            holder.tvLogCashDiff.setText("✔ Chốt ca & Tính giờ công");
            holder.tvLogCashDiff.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
        } else {
            // Cash Details for Giữ Cash
            String cashDetail = "Két: Đầu " + FormatUtils.formatCurrency(log.getOpeningCash()) +
                    " + Bán " + FormatUtils.formatCurrency(log.getCashSales()) +
                    " = Đếm " + FormatUtils.formatCurrency(log.getClosingCash());
            holder.tvLogCashDetails.setText(cashDetail);

            int diff = log.getCashDifference();
            if (diff == 0) {
                holder.tvLogCashDiff.setText("✔ Khớp két (0đ)");
                holder.tvLogCashDiff.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
            } else if (diff < 0) {
                holder.tvLogCashDiff.setText("🚨 Lệch thiếu " + FormatUtils.formatCurrency(Math.abs(diff)));
                holder.tvLogCashDiff.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
            } else {
                holder.tvLogCashDiff.setText("➕ Dư tiền " + FormatUtils.formatCurrency(diff));
                holder.tvLogCashDiff.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
            }
        }

        holder.tvLogWageEarned.setText(FormatUtils.formatCurrency(log.getWageEarned()));
        holder.tvLogNote.setText("Ghi chú: " + (log.getNote() != null ? log.getNote() : "Không có"));
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLogStaffName, tvLogAttBadge, tvLogShiftAndTime, tvLogCashDetails, tvLogCashDiff, tvLogWageEarned, tvLogNote;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLogStaffName = itemView.findViewById(R.id.tvLogStaffName);
            tvLogAttBadge = itemView.findViewById(R.id.tvLogAttBadge);
            tvLogShiftAndTime = itemView.findViewById(R.id.tvLogShiftAndTime);
            tvLogCashDetails = itemView.findViewById(R.id.tvLogCashDetails);
            tvLogCashDiff = itemView.findViewById(R.id.tvLogCashDiff);
            tvLogWageEarned = itemView.findViewById(R.id.tvLogWageEarned);
            tvLogNote = itemView.findViewById(R.id.tvLogNote);
        }
    }
}
