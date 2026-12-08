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
import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartChangeListener {
        void onQuantityChanged(int position, int newQuantity);

        void onItemDeleted(int position);
    }

    private final Context context;
    private final List<CartItem> cartItems;
    private final OnCartChangeListener listener;

    public CartAdapter(Context context, List<CartItem> cartItems, OnCartChangeListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        String productName = item.getProduct() != null ? item.getProduct().getName() : "Sản phẩm";
        holder.tvCartProductName.setText(productName);

        String sizeText = item.getSize() != null ? item.getSize() : "S";
        String toppingText = (item.getToppings() != null && !item.getToppings().trim().isEmpty()) ? item.getToppings() : "Không";
        holder.tvCartDetails.setText("Size: " + sizeText + " | Topping: " + toppingText);

        holder.tvCartTotalPrice.setText(FormatUtils.formatCurrency(item.getTotalPrice()));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        if (item.getProduct() != null) {
            ImageUtils.bindProductImage(context, item.getProduct().getImageResName(), item.getProduct().getCategory(), holder.imgCartPhoto, holder.tvCartEmoji);
        }

        holder.btnMinus.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onQuantityChanged(pos, item.getQuantity() - 1);
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onQuantityChanged(pos, item.getQuantity() + 1);
            }
        });

        holder.btnDeleteCartItem.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onItemDeleted(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCartPhoto;
        TextView tvCartEmoji, tvCartProductName, tvCartDetails, tvCartTotalPrice, tvQuantity;
        Button btnMinus, btnPlus, btnDeleteCartItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCartPhoto = itemView.findViewById(R.id.imgCartPhoto);
            tvCartEmoji = itemView.findViewById(R.id.tvCartEmoji);
            tvCartProductName = itemView.findViewById(R.id.tvCartProductName);
            tvCartDetails = itemView.findViewById(R.id.tvCartDetails);
            tvCartTotalPrice = itemView.findViewById(R.id.tvCartTotalPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnDeleteCartItem = itemView.findViewById(R.id.btnDeleteCartItem);
        }
    }
}
