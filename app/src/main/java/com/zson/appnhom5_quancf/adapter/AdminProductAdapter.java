package com.zson.appnhom5_quancf.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.List;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ViewHolder> {

    public interface OnAdminProductActionListener {
        void onEditProduct(Product product);

        void onDeleteProduct(Product product);

        void onManageRecipe(Product product);
    }

    private final Context context;
    private List<Product> productList;
    private final OnAdminProductActionListener listener;

    public AdminProductAdapter(Context context, List<Product> productList, OnAdminProductActionListener listener) {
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvAdminProductName.setText(product.getName());
        holder.tvAdminProductCategory.setText(product.getCategory());
        holder.tvAdminProductPrice.setText(FormatUtils.formatCurrency(product.getPrice()));

        ImageUtils.bindProductImage(context, product.getImageResName(), product.getCategory(), holder.imgAdminProductPhoto, holder.tvAdminProductEmoji);

        View.OnClickListener editListener = v -> {
            if (listener != null) {
                listener.onEditProduct(product);
            }
        };

        holder.btnEditProduct.setOnClickListener(editListener);
        if (holder.cardAdminPhoto != null) {
            holder.cardAdminPhoto.setOnClickListener(editListener);
        }

        if (holder.btnRecipeProduct != null) {
            holder.btnRecipeProduct.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onManageRecipe(product);
                }
            });
        }

        holder.btnDeleteProduct.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteProduct(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View cardAdminPhoto;
        ImageView imgAdminProductPhoto;
        TextView tvAdminProductEmoji, tvAdminProductName, tvAdminProductCategory, tvAdminProductPrice;
        Button btnRecipeProduct, btnEditProduct, btnDeleteProduct;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardAdminPhoto = itemView.findViewById(R.id.cardAdminPhoto);
            imgAdminProductPhoto = itemView.findViewById(R.id.imgAdminProductPhoto);
            tvAdminProductEmoji = itemView.findViewById(R.id.tvAdminProductEmoji);
            tvAdminProductName = itemView.findViewById(R.id.tvAdminProductName);
            tvAdminProductCategory = itemView.findViewById(R.id.tvAdminProductCategory);
            tvAdminProductPrice = itemView.findViewById(R.id.tvAdminProductPrice);
            btnRecipeProduct = itemView.findViewById(R.id.btnRecipeProduct);
            btnEditProduct = itemView.findViewById(R.id.btnEditProduct);
            btnDeleteProduct = itemView.findViewById(R.id.btnDeleteProduct);
        }
    }
}
