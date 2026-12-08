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
import com.zson.appnhom5_quancf.model.StockTransaction;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;
import java.util.Locale;

public class StockTransactionAdapter extends RecyclerView.Adapter<StockTransactionAdapter.ViewHolder> {

    private final Context context;
    private List<StockTransaction> txList;

    public StockTransactionAdapter(Context context, List<StockTransaction> txList) {
        this.context = context;
        this.txList = txList;
    }

    public void updateList(List<StockTransaction> newList) {
        this.txList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_stock_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockTransaction tx = txList.get(position);

        String ingName = tx.getIngredientName() != null ? tx.getIngredientName() : "Nguyên liệu";
        String unit = tx.getUnit() != null ? tx.getUnit() : "";
        holder.tvTxIngredientName.setText(ingName);
        holder.tvTxNote.setText("Ghi chú: " + (tx.getNote() != null ? tx.getNote() : ""));

        String staffName = tx.getStaffName() != null ? tx.getStaffName() : "Hệ thống";
        String timeStr = tx.getCreatedAt() != null ? tx.getCreatedAt() : "";
        holder.tvTxStaffAndDate.setText("Thực hiện: " + staffName + " • " + timeStr);

        setupTypeAndQty(holder, tx, unit);
    }

    private void setupTypeAndQty(ViewHolder holder, StockTransaction tx, String unit) {
        String type = tx.getType() != null ? tx.getType() : "NHAP_KHO";

        switch (type) {
            case "NHAP_KHO":
                holder.tvTxTypeBadge.setText("📥 NHẬP KHO");
                holder.tvTxTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
                ViewCompat.setBackgroundTintList(holder.tvTxTypeBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_green_light)));

                String addQtyStr = String.format(Locale.getDefault(), "+%.1f %s", tx.getQuantity(), unit);
                if (tx.getTotalCost() > 0) {
                    addQtyStr += " (" + FormatUtils.formatCurrency(tx.getTotalCost()) + ")";
                }
                holder.tvTxQtyChange.setText(addQtyStr);
                holder.tvTxQtyChange.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
                break;

            case "XUAT_PHA_CHE":
                holder.tvTxTypeBadge.setText("☕ XUẤT PHA CHẾ");
                holder.tvTxTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.status_making_text));
                ViewCompat.setBackgroundTintList(holder.tvTxTypeBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_making_bg)));

                String brewQtyStr = String.format(Locale.getDefault(), "-%.1f %s", tx.getQuantity(), unit);
                holder.tvTxQtyChange.setText(brewQtyStr);
                holder.tvTxQtyChange.setTextColor(ContextCompat.getColor(context, R.color.status_making_text));
                break;

            case "XUAT_HUY":
            default:
                holder.tvTxTypeBadge.setText("🗑️ XUẤT HỦY");
                holder.tvTxTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
                ViewCompat.setBackgroundTintList(holder.tvTxTypeBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_bg)));

                String cancelQtyStr = String.format(Locale.getDefault(), "-%.1f %s", tx.getQuantity(), unit);
                holder.tvTxQtyChange.setText(cancelQtyStr);
                holder.tvTxQtyChange.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return txList != null ? txList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTxTypeBadge, tvTxQtyChange, tvTxIngredientName, tvTxNote, tvTxStaffAndDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTxTypeBadge = itemView.findViewById(R.id.tvTxTypeBadge);
            tvTxQtyChange = itemView.findViewById(R.id.tvTxQtyChange);
            tvTxIngredientName = itemView.findViewById(R.id.tvTxIngredientName);
            tvTxNote = itemView.findViewById(R.id.tvTxNote);
            tvTxStaffAndDate = itemView.findViewById(R.id.tvTxStaffAndDate);
        }
    }
}
