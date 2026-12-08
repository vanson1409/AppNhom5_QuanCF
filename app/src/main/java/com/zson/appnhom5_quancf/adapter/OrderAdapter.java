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
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    private final Context context;
    private List<Order> orderList;
    private final OnOrderClickListener listener;

    public OrderAdapter(Context context, List<Order> orderList, OnOrderClickListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    public void updateList(List<Order> newList) {
        this.orderList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvOrderId.setText("#DH" + order.getId());

        String customer = (order.getCustomerName() != null && !order.getCustomerName().isEmpty())
                ? order.getCustomerName() : "Khách hàng";
        String date = order.getOrderDate() != null ? order.getOrderDate() : "";
        holder.tvOrderCustomerAndDate.setText("Khách: " + customer + " • " + date);

        holder.tvOrderPaymentMethod.setText("Thanh toán: " + (order.getPaymentMethod() != null ? order.getPaymentMethod() : "Tiền mặt"));
        holder.tvOrderFinalAmount.setText(FormatUtils.formatCurrency(order.getFinalAmount()));

        setupStatusBadge(holder.tvOrderStatus, order.getStatus());
        setupPaymentStatusText(holder.tvOrderPaymentStatus, order.getPaymentStatus());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    private void setupStatusBadge(TextView tvStatus, String status) {
        if (status == null) status = "CHO_DUYET";
        int textColorRes;
        int bgColorRes;
        String statusText;

        switch (status) {
            case "DANG_PHA":
                statusText = "Đang pha chế";
                textColorRes = R.color.status_making_text;
                bgColorRes = R.color.status_making_bg;
                break;
            case "HOAN_THANH":
                statusText = "Hoàn thành";
                textColorRes = R.color.accent_green;
                bgColorRes = R.color.accent_green_light;
                break;
            case "DA_HUY":
                statusText = "Đã hủy";
                textColorRes = R.color.danger_red;
                bgColorRes = R.color.danger_bg;
                break;
            case "CHO_DUYET":
            default:
                statusText = "Chờ duyệt";
                textColorRes = R.color.status_pending_text;
                bgColorRes = R.color.status_pending_bg;
                break;
        }

        tvStatus.setText(statusText);
        tvStatus.setTextColor(ContextCompat.getColor(context, textColorRes));
        int bgColor = ContextCompat.getColor(context, bgColorRes);
        ViewCompat.setBackgroundTintList(tvStatus, ColorStateList.valueOf(bgColor));
    }

    private void setupPaymentStatusText(TextView tvPaymentStatus, String paymentStatus) {
        if (paymentStatus == null) paymentStatus = "CHUA_THANH_TOAN";

        switch (paymentStatus) {
            case "CHO_XAC_NHAN_QR":
                tvPaymentStatus.setText("⏳ Chờ NV xác nhận QR");
                tvPaymentStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
                break;
            case "DA_THANH_TOAN":
                tvPaymentStatus.setText("✔ Đã thanh toán");
                tvPaymentStatus.setTextColor(ContextCompat.getColor(context, R.color.accent_green));
                break;
            case "CHUA_THANH_TOAN":
            default:
                tvPaymentStatus.setText("💵 Thu tiền mặt khi giao");
                tvPaymentStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
                break;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderCustomerAndDate, tvOrderPaymentMethod, tvOrderPaymentStatus, tvOrderFinalAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderCustomerAndDate = itemView.findViewById(R.id.tvOrderCustomerAndDate);
            tvOrderPaymentMethod = itemView.findViewById(R.id.tvOrderPaymentMethod);
            tvOrderPaymentStatus = itemView.findViewById(R.id.tvOrderPaymentStatus);
            tvOrderFinalAmount = itemView.findViewById(R.id.tvOrderFinalAmount);
        }
    }
}
