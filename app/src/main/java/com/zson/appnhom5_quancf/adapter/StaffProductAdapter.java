package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.List;

public class StaffProductAdapter extends RecyclerView.Adapter<StaffProductAdapter.ViewHolder> {

    public interface OnAvailabilityChangeListener {
        void onAvailabilityChanged(Product product, boolean isAvailable);
    }

    private final Context context;
    private List<Product> productList;
    private final OnAvailabilityChangeListener listener;

    public StaffProductAdapter(Context context, List<Product> productList, OnAvailabilityChangeListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    public void updateList(List<Product> newList) {
        this.productList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_staff_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvStaffProductName.setText(product.getName());
        holder.tvStaffProductInfo.setText(product.getCategory() + " • " + FormatUtils.formatCurrency(product.getPrice()));

        ImageUtils.bindProductImage(context, product.getImageResName(), product.getCategory(), holder.imgStaffProductPhoto, holder.tvStaffProductEmoji);

        holder.swAvailability.setOnCheckedChangeListener(null);
        holder.swAvailability.setChecked(product.isAvailable());

        updateSwitchTextStyle(holder.swAvailability, product.isAvailable());

        holder.swAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            product.setAvailable(isChecked);
            updateSwitchTextStyle(holder.swAvailability, isChecked);
            if (listener != null) {
                listener.onAvailabilityChanged(product, isChecked);
            }
        });
    }

    private void updateSwitchTextStyle(SwitchCompat sw, boolean isChecked) {
        if (isChecked) {
            sw.setText("Còn hàng");
            sw.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
        } else {
            sw.setText("Tạm hết");
            sw.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
        }
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgStaffProductPhoto;
        TextView tvStaffProductEmoji, tvStaffProductName, tvStaffProductInfo;
        SwitchCompat swAvailability;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgStaffProductPhoto = itemView.findViewById(R.id.imgStaffProductPhoto);
            tvStaffProductEmoji = itemView.findViewById(R.id.tvStaffProductEmoji);
            tvStaffProductName = itemView.findViewById(R.id.tvStaffProductName);
            tvStaffProductInfo = itemView.findViewById(R.id.tvStaffProductInfo);
            swAvailability = itemView.findViewById(R.id.swAvailability);
        }
    }
}
