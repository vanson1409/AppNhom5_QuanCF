package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.StaffPayroll;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;
import java.util.Locale;

public class StaffPayrollAdapter extends RecyclerView.Adapter<StaffPayrollAdapter.ViewHolder> {

    public interface OnPayrollActionListener {
        void onChangeHourlyRate(StaffPayroll payroll);
    }

    private final Context context;
    private List<StaffPayroll> list;
    private final OnPayrollActionListener listener;

    public StaffPayrollAdapter(Context context, List<StaffPayroll> list, OnPayrollActionListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<StaffPayroll> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_staff_payroll, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StaffPayroll payroll = list.get(position);

        holder.tvPayrollStaffName.setText(payroll.getFullName() != null ? payroll.getFullName() : "Nhân viên");

        String levelLabel = User.getStaffLevelLabel(payroll.getStaffLevel());
        holder.tvPayrollUsernameAndRate.setText("@" + payroll.getUsername() + " • " + levelLabel + " (" + FormatUtils.formatCurrency(payroll.getHourlyRate()) + "/h)");
        holder.tvPayrollTotalWage.setText(FormatUtils.formatCurrency(payroll.getTotalWage()));

        String statsDetail = String.format(Locale.getDefault(), "Đã trực: %d ca • Tổng: %.1fh • Trễ: %d lần",
                payroll.getTotalShifts(), payroll.getTotalHours(), payroll.getLateCount());
        holder.tvPayrollStatsDetail.setText(statsDetail);

        holder.btnEditHourlyRate.setText("✏️ Xét bậc lương");
        holder.btnEditHourlyRate.setOnClickListener(v -> {
            if (listener != null) listener.onChangeHourlyRate(payroll);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPayrollStaffName, tvPayrollUsernameAndRate, tvPayrollTotalWage, tvPayrollStatsDetail;
        Button btnEditHourlyRate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPayrollStaffName = itemView.findViewById(R.id.tvPayrollStaffName);
            tvPayrollUsernameAndRate = itemView.findViewById(R.id.tvPayrollUsernameAndRate);
            tvPayrollTotalWage = itemView.findViewById(R.id.tvPayrollTotalWage);
            tvPayrollStatsDetail = itemView.findViewById(R.id.tvPayrollStatsDetail);
            btnEditHourlyRate = itemView.findViewById(R.id.btnEditHourlyRate);
        }
    }
}
