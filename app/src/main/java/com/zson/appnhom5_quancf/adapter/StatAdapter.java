package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.StatItem;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;

public class StatAdapter extends RecyclerView.Adapter<StatAdapter.ViewHolder> {

    private final Context context;
    private List<StatItem> statList;
    private int maxRevenue;

    public StatAdapter(Context context, List<StatItem> statList, int maxRevenue) {
        this.context = context;
        this.statList = statList;
        this.maxRevenue = maxRevenue > 0 ? maxRevenue : 1;
    }

    public void updateData(List<StatItem> newList, int newMaxRevenue) {
        this.statList = newList;
        this.maxRevenue = newMaxRevenue > 0 ? newMaxRevenue : 1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StatItem item = statList.get(position);
        holder.tvStatLabel.setText(item.getLabel());
        holder.tvStatQuantity.setText("Đã bán: " + item.getTotalQuantity() + " sản phẩm");
        holder.tvStatRevenue.setText(FormatUtils.formatCurrency(item.getTotalRevenue()));

        int percentage = (int) (((float) item.getTotalRevenue() / maxRevenue) * 100);
        holder.pbStatRatio.setProgress(Math.min(100, Math.max(1, percentage)));
    }

    @Override
    public int getItemCount() {
        return statList != null ? statList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStatLabel, tvStatQuantity, tvStatRevenue;
        ProgressBar pbStatRatio;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatLabel = itemView.findViewById(R.id.tvStatLabel);
            tvStatQuantity = itemView.findViewById(R.id.tvStatQuantity);
            tvStatRevenue = itemView.findViewById(R.id.tvStatRevenue);
            pbStatRatio = itemView.findViewById(R.id.pbStatRatio);
        }
    }
}
