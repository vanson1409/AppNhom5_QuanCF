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
import com.zson.appnhom5_quancf.model.WorkSchedule;

import java.util.List;

public class WorkScheduleAdapter extends RecyclerView.Adapter<WorkScheduleAdapter.ViewHolder> {

    public interface OnScheduleActionListener {
        void onRemoveSchedule(WorkSchedule schedule);
    }

    private final Context context;
    private List<WorkSchedule> list;
    private final boolean isAdmin;
    private final OnScheduleActionListener listener;

    public WorkScheduleAdapter(Context context, List<WorkSchedule> list, boolean isAdmin, OnScheduleActionListener listener) {
        this.context = context;
        this.list = list;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void updateList(List<WorkSchedule> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_work_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkSchedule sched = list.get(position);

        holder.tvSchedStaffName.setText(sched.getStaffName() != null ? sched.getStaffName() : "Nhân viên");
        holder.tvSchedShiftAndPos.setText(WorkSchedule.getShiftLabel(sched.getShiftCode()) + " • " + (sched.getPositionNote() != null ? sched.getPositionNote() : "Nhiệm vụ chung"));
        holder.tvSchedColleagues.setText("Ngày trực: " + sched.getWorkDate());

        if (isAdmin) {
            holder.btnRemoveSched.setVisibility(View.VISIBLE);
            holder.btnRemoveSched.setOnClickListener(v -> {
                if (listener != null) listener.onRemoveSchedule(sched);
            });
        } else {
            holder.btnRemoveSched.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSchedStaffName, tvSchedShiftAndPos, tvSchedColleagues;
        Button btnRemoveSched;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSchedStaffName = itemView.findViewById(R.id.tvSchedStaffName);
            tvSchedShiftAndPos = itemView.findViewById(R.id.tvSchedShiftAndPos);
            tvSchedColleagues = itemView.findViewById(R.id.tvSchedColleagues);
            btnRemoveSched = itemView.findViewById(R.id.btnRemoveSched);
        }
    }
}
