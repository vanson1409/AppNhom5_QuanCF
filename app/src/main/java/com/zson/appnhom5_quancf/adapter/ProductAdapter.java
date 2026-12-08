package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private final Context context;
    private List<Product> productList;
    private final OnProductClickListener listener;

    public ProductAdapter(Context context, List<Product> productList, OnProductClickListener listener) {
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvProductName.setText(product.getName());
        holder.tvProductCategory.setText(product.getCategory());
        holder.tvProductPrice.setText(FormatUtils.formatCurrency(product.getPrice()));

        ImageUtils.bindProductImage(context, product.getImageResName(), product.getCategory(), holder.imgProductPhoto, holder.tvProductEmoji);

        if (product.isAvailable()) {
            holder.btnSelectProduct.setText("+ Chọn");
            holder.btnSelectProduct.setBackgroundResource(R.drawable.bg_btn_primary);
            holder.btnSelectProduct.setTextColor(ContextCompat.getColor(context, R.color.bg_white));
            holder.btnSelectProduct.setEnabled(true);

            View.OnClickListener clickListener = v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            };
            holder.itemView.setOnClickListener(clickListener);
            holder.btnSelectProduct.setOnClickListener(clickListener);
        } else {
            holder.btnSelectProduct.setText("Tạm hết");
            holder.btnSelectProduct.setBackgroundResource(R.drawable.bg_btn_outline);
            holder.btnSelectProduct.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.btnSelectProduct.setEnabled(false);

            View.OnClickListener unavailableListener = v ->
                    Toast.makeText(context, "Món này hiện đang tạm hết hàng!", Toast.LENGTH_SHORT).show();

            holder.itemView.setOnClickListener(unavailableListener);
            holder.btnSelectProduct.setOnClickListener(unavailableListener);
        }
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProductPhoto;
        TextView tvProductEmoji, tvProductName, tvProductCategory, tvProductPrice;
        Button btnSelectProduct;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProductPhoto = itemView.findViewById(R.id.imgProductPhoto);
            tvProductEmoji = itemView.findViewById(R.id.tvProductEmoji);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategory = itemView.findViewById(R.id.tvProductCategory);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            btnSelectProduct = itemView.findViewById(R.id.btnSelectProduct);
        }
    }
}
