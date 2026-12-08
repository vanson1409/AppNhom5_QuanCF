package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.OrderAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private Button btnBackOrderHistory;
    private TextView tvEmptyOrders;
    private RecyclerView rvOrders;

    private OrderAdapter orderAdapter;
    private List<Order> orderList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        loadOrders();
    }

    private void initViews() {
        btnBackOrderHistory = findViewById(R.id.btnBackOrderHistory);
        tvEmptyOrders = findViewById(R.id.tvEmptyOrders);
        rvOrders = findViewById(R.id.rvOrders);

        btnBackOrderHistory.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(this, orderList, this::showOrderDetailDialog);
        rvOrders.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        if (sessionManager.isAdmin()) {
            orderList = dbHelper.getAllOrders();
        } else {
            orderList = dbHelper.getOrdersByUserId(sessionManager.getUserId());
        }

        if (orderList == null || orderList.isEmpty()) {
            tvEmptyOrders.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
        } else {
            tvEmptyOrders.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);
            orderAdapter.updateList(orderList);
        }
    }

    private void showOrderDetailDialog(Order order) {
        List<CartItem> details = dbHelper.getOrderDetailsByOrderId(order.getId());

        StringBuilder sb = new StringBuilder();
        sb.append("👤 Khách hàng: ").append(order.getCustomerName()).append("\n");
        sb.append("📅 Ngày đặt: ").append(order.getOrderDate()).append("\n");
        sb.append("💳 Thanh toán: ").append(order.getPaymentMethod()).append("\n");
        sb.append("📌 Trạng thái: ").append(getFriendlyStatus(order.getStatus())).append("\n\n");
        sb.append("--- CHI TIẾT SẢN PHẨM ---\n");

        if (details != null && !details.isEmpty()) {
            for (int i = 0; i < details.size(); i++) {
                CartItem item = details.get(i);
                String pName = item.getProduct() != null ? item.getProduct().getName() : "Món";
                sb.append(i + 1).append(". ").append(pName)
                        .append(" (Size ").append(item.getSize()).append(")\n")
                        .append("   Topping: ").append(item.getToppings()).append("\n")
                        .append("   SL: ").append(item.getQuantity())
                        .append(" x ").append(FormatUtils.formatCurrency(item.getUnitPrice()))
                        .append(" = ").append(FormatUtils.formatCurrency(item.getTotalPrice())).append("\n\n");
            }
        } else {
            sb.append("(Không tìm thấy chi tiết sản phẩm)\n\n");
        }

        sb.append("Tạm tính: ").append(FormatUtils.formatCurrency(order.getTotalAmount())).append("\n");
        sb.append("Giảm giá: -").append(FormatUtils.formatCurrency(order.getDiscountAmount())).append("\n");
        sb.append("TỔNG CỘNG: ").append(FormatUtils.formatCurrency(order.getFinalAmount()));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chi tiết đơn hàng #" + order.getId());
        builder.setMessage(sb.toString());

        builder.setPositiveButton("Đóng", (dialog, which) -> dialog.dismiss());

        // Allow cancellation if status is CHO_DUYET
        if ("CHO_DUYET".equalsIgnoreCase(order.getStatus())) {
            builder.setNegativeButton("HỦY ĐƠN HÀNG", (dialog, which) -> {
                boolean success = dbHelper.updateOrderStatus(order.getId(), "DA_HUY");
                if (success) {
                    Toast.makeText(this, "Đã hủy đơn hàng #" + order.getId(), Toast.LENGTH_SHORT).show();
                    loadOrders();
                } else {
                    Toast.makeText(this, "Không thể hủy đơn hàng!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        builder.create().show();
    }

    private String getFriendlyStatus(String status) {
        if (status == null) return "Chờ duyệt";
        switch (status) {
            case "DANG_PHA":
                return "Đang pha chế";
            case "HOAN_THANH":
                return "Hoàn thành";
            case "DA_HUY":
                return "Đã hủy";
            case "CHO_DUYET":
            default:
                return "Chờ duyệt";
        }
    }
}
