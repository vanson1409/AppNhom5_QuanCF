package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.Ingredient;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;
import java.util.Locale;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.ViewHolder> {

    public interface OnIngredientActionListener {
        void onImportStock(Ingredient ingredient);

        void onExportStock(Ingredient ingredient);

        void onEditIngredient(Ingredient ingredient);

        void onDeleteIngredient(Ingredient ingredient);
    }

    private final Context context;
    private List<Ingredient> ingredientList;
    private final boolean isAdmin;
    private final OnIngredientActionListener listener;

    public IngredientAdapter(Context context, List<Ingredient> ingredientList, boolean isAdmin, OnIngredientActionListener listener) {
        this.context = context;
        this.ingredientList = ingredientList;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void updateList(List<Ingredient> newList) {
        this.ingredientList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ingredient ing = ingredientList.get(position);

        holder.tvIngName.setText(ing.getName());
        holder.tvIngEmoji.setText(getEmojiByCategory(ing.getCategory()));
        holder.tvIngCategoryAndCost.setText(ing.getCategory() + " • Vốn: " + FormatUtils.formatCurrency(ing.getUnitCost()) + "/" + ing.getUnit());

        String stockStr = String.format(Locale.getDefault(), "Tồn: %.1f %s (Min: %.1f %s)",
                ing.getStockQuantity(), ing.getUnit(), ing.getMinStock(), ing.getUnit());
        holder.tvIngStockQty.setText(stockStr);

        // Status Badge & Progress Bar Styling
        if (ing.isOutOfStock()) {
            holder.tvIngStatusBadge.setText("🚨 HẾT SẠCH");
            holder.tvIngStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
            ViewCompat.setBackgroundTintList(holder.tvIngStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_bg)));

            holder.pbIngRatio.setProgress(1);
            holder.pbIngRatio.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_red)));
        } else if (ing.isLowStock()) {
            holder.tvIngStatusBadge.setText("⚠️ Sắp hết");
            holder.tvIngStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
            ViewCompat.setBackgroundTintList(holder.tvIngStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_bg)));

            int maxVal = (int) Math.max(1, ing.getMinStock() * 2);
            int progress = (int) Math.min(100, Math.max(1, (ing.getStockQuantity() / maxVal) * 100));
            holder.pbIngRatio.setProgress(progress);
            holder.pbIngRatio.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger_red)));
        } else {
            holder.tvIngStatusBadge.setText("✔ Đủ tồn kho");
            holder.tvIngStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
            ViewCompat.setBackgroundTintList(holder.tvIngStatusBadge, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_green_light)));

            double maxVal = ing.getMinStock() > 0 ? ing.getMinStock() * 3 : ing.getStockQuantity();
            int progress = (int) Math.min(100, Math.max(1, (ing.getStockQuantity() / maxVal) * 100));
            holder.pbIngRatio.setProgress(progress);
            holder.pbIngRatio.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent_green)));
        }

        // Action Buttons Row 2 Visibility for Admin vs Staff
        if (isAdmin) {
            if (holder.layoutAdminIngActions != null) holder.layoutAdminIngActions.setVisibility(View.VISIBLE);
        } else {
            if (holder.layoutAdminIngActions != null) holder.layoutAdminIngActions.setVisibility(View.GONE);
        }

        // Button Listeners
        holder.btnImportStock.setOnClickListener(v -> {
            if (listener != null) listener.onImportStock(ing);
        });

        holder.btnExportStock.setOnClickListener(v -> {
            if (listener != null) listener.onExportStock(ing);
        });

        holder.btnEditIng.setOnClickListener(v -> {
            if (listener != null) listener.onEditIngredient(ing);
        });

        holder.btnDeleteIng.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteIngredient(ing);
        });
    }

    @Override
    public int getItemCount() {
        return ingredientList != null ? ingredientList.size() : 0;
    }

    private String getEmojiByCategory(String category) {
        if (category == null) return "📦";
        switch (category.trim()) {
            case "Cà phê & Trà":
                return "🫘";
            case "Sữa & Kem":
                return "🥛";
            case "Topping & Mứt":
                return "🍑";
            case "Bao bì & Ly":
                return "🥤";
            default:
                return "📦";
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIngEmoji, tvIngName, tvIngCategoryAndCost, tvIngStatusBadge, tvIngStockQty;
        ProgressBar pbIngRatio;
        View layoutAdminIngActions;
        Button btnImportStock, btnExportStock, btnEditIng, btnDeleteIng;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIngEmoji = itemView.findViewById(R.id.tvIngEmoji);
            tvIngName = itemView.findViewById(R.id.tvIngName);
            tvIngCategoryAndCost = itemView.findViewById(R.id.tvIngCategoryAndCost);
            tvIngStatusBadge = itemView.findViewById(R.id.tvIngStatusBadge);
            tvIngStockQty = itemView.findViewById(R.id.tvIngStockQty);
            pbIngRatio = itemView.findViewById(R.id.pbIngRatio);

            layoutAdminIngActions = itemView.findViewById(R.id.layoutAdminIngActions);
            btnImportStock = itemView.findViewById(R.id.btnImportStock);
            btnExportStock = itemView.findViewById(R.id.btnExportStock);
            btnEditIng = itemView.findViewById(R.id.btnEditIng);
            btnDeleteIng = itemView.findViewById(R.id.btnDeleteIng);
        }
    }
}
