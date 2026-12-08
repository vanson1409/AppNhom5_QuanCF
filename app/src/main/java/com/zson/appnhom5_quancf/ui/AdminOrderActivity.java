package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.OrderAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.NotificationHelper;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AdminOrderActivity extends AppCompatActivity {

    private Button btnBackAdminOrder;
    private Button btnFilterAll, btnFilterPending, btnFilterMaking, btnFilterCompleted, btnFilterCanceled;
    private Button[] filterButtons;

    private TextView tvAdminEmptyOrders;
    private RecyclerView rvAdminOrders;

    private OrderAdapter orderAdapter;
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String selectedStatusFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadOrders();
    }

    private void initViews() {
        btnBackAdminOrder = findViewById(R.id.btnBackAdminOrder);

        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPending = findViewById(R.id.btnFilterPending);
        btnFilterMaking = findViewById(R.id.btnFilterMaking);
        btnFilterCompleted = findViewById(R.id.btnFilterCompleted);
        btnFilterCanceled = findViewById(R.id.btnFilterCanceled);
        filterButtons = new Button[]{btnFilterAll, btnFilterPending, btnFilterMaking, btnFilterCompleted, btnFilterCanceled};

        tvAdminEmptyOrders = findViewById(R.id.tvAdminEmptyOrders);
        rvAdminOrders = findViewById(R.id.rvAdminOrders);
    }

    private void setupRecyclerView() {
        rvAdminOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(this, filteredOrders, this::showOrderManageDialog);
        rvAdminOrders.setAdapter(orderAdapter);
    }

    private void setupListeners() {
        btnBackAdminOrder.setOnClickListener(v -> finish());

        btnFilterAll.setOnClickListener(v -> selectFilter("ALL", btnFilterAll));
        btnFilterPending.setOnClickListener(v -> selectFilter("CHO_DUYET", btnFilterPending));
        btnFilterMaking.setOnClickListener(v -> selectFilter("DANG_PHA", btnFilterMaking));
        btnFilterCompleted.setOnClickListener(v -> selectFilter("HOAN_THANH", btnFilterCompleted));
        btnFilterCanceled.setOnClickListener(v -> selectFilter("DA_HUY", btnFilterCanceled));
    }

    private void selectFilter(String statusFilter, Button selectedBtn) {
        selectedStatusFilter = statusFilter;
        for (Button btn : filterButtons) {
            if (btn == selectedBtn) {
                btn.setBackgroundResource(R.drawable.bg_btn_primary);
                btn.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_btn_outline);
                btn.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            }
        }
        applyFilter();
    }

    private void loadOrders() {
        allOrders = dbHelper.getAllOrders();
        applyFilter();
    }

    private void applyFilter() {
        filteredOrders.clear();
        if (allOrders != null) {
            for (Order o : allOrders) {
                if ("ALL".equalsIgnoreCase(selectedStatusFilter) || selectedStatusFilter.equalsIgnoreCase(o.getStatus())) {
                    filteredOrders.add(o);
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            tvAdminEmptyOrders.setVisibility(View.VISIBLE);
            rvAdminOrders.setVisibility(View.GONE);
        } else {
            tvAdminEmptyOrders.setVisibility(View.GONE);
            rvAdminOrders.setVisibility(View.VISIBLE);
            orderAdapter.updateList(filteredOrders);
        }
    }

    private void showOrderManageDialog(Order order) {
        List<CartItem> details = dbHelper.getOrderDetailsByOrderId(order.getId());

        StringBuilder sb = new StringBuilder();
        sb.append("👤 Khách hàng: ").append(order.getCustomerName()).append("\n");
        sb.append("📅 Ngày đặt: ").append(order.getOrderDate()).append("\n");
        sb.append("💳 Thanh toán: ").append(order.getPaymentMethod()).append("\n");
        sb.append("📌 Trạng thái đơn: ").append(getFriendlyStatus(order.getStatus())).append("\n");
        sb.append("💰 Trạng thái tiền: ").append(getFriendlyPaymentStatus(order.getPaymentStatus())).append("\n\n");

        if ("CHO_XAC_NHAN_QR".equalsIgnoreCase(order.getPaymentStatus())) {
            sb.append("⚠️ KHÁCH ĐÃ BẤM ĐÃ CHUYỂN KHOẢN VIETQR\nVui lòng kiểm tra tài khoản ngân hàng MBBank trước khi xác nhận!\n\n");
        }

        sb.append("--- CHI TIẾT ĐƠN HÀNG ---\n");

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
        }

        sb.append("TỔNG TẠM TÍNH: ").append(FormatUtils.formatCurrency(order.getTotalAmount())).append("\n");
        sb.append("GIẢM GIÁ: -").append(FormatUtils.formatCurrency(order.getDiscountAmount())).append("\n");
        sb.append("TỔNG THANH TOÁN: ").append(FormatUtils.formatCurrency(order.getFinalAmount()));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Duyệt đơn hàng #" + order.getId());
        builder.setMessage(sb.toString());

        builder.setNeutralButton("Đóng", (dialog, which) -> dialog.dismiss());

        String currentStatus = order.getStatus() != null ? order.getStatus() : "CHO_DUYET";
        boolean isPendingQr = "CHO_XAC_NHAN_QR".equalsIgnoreCase(order.getPaymentStatus());

        if (isPendingQr && "CHO_DUYET".equalsIgnoreCase(currentStatus)) {
            builder.setPositiveButton("✔ Xác nhận ĐÃ NHẬN TIỀN & Pha chế", (dialog, which) -> {
                dbHelper.updateOrderPaymentStatus(order.getId(), "DA_THANH_TOAN");
                updateStatusAndNotify(order, "DANG_PHA");
            });
            builder.setNegativeButton("Từ chối (Chưa nhận tiền)", (dialog, which) ->
                    updateStatusAndNotify(order, "DA_HUY")
            );
        } else if ("CHO_DUYET".equalsIgnoreCase(currentStatus)) {
            builder.setPositiveButton("Chuyển: Đang pha chế", (dialog, which) ->
                    updateStatusAndNotify(order, "DANG_PHA")
            );
            builder.setNegativeButton("Hủy đơn", (dialog, which) ->
                    updateStatusAndNotify(order, "DA_HUY")
            );
        } else if ("DANG_PHA".equalsIgnoreCase(currentStatus)) {
            builder.setPositiveButton("✔ Hoàn thành & Giao nước", (dialog, which) -> {
                dbHelper.updateOrderPaymentStatus(order.getId(), "DA_THANH_TOAN");
                updateStatusAndNotify(order, "HOAN_THANH");
            });
            builder.setNegativeButton("Hủy đơn", (dialog, which) ->
                    updateStatusAndNotify(order, "DA_HUY")
            );
        }

        builder.create().show();
    }

    private void updateStatusAndNotify(Order order, String newStatus) {
        boolean success = dbHelper.updateOrderStatus(order.getId(), newStatus);
        if (success) {
            String statusText = getFriendlyStatus(newStatus);
            NotificationHelper.sendOrderStatusNotification(this, order.getId(), statusText);
            Toast.makeText(this, "Đã cập nhật đơn #" + order.getId() + " sang [" + statusText + "]", Toast.LENGTH_SHORT).show();

            if ("HOAN_THANH".equalsIgnoreCase(newStatus)) {
                String stockReport = dbHelper.deductStockForCompletedOrder(order.getId(), sessionManager.getUserId());
                new AlertDialog.Builder(this)
                        .setTitle("Báo cáo xuất kho pha chế đơn #" + order.getId())
                        .setMessage(stockReport)
                        .setPositiveButton("Đã hiểu", (dialog, which) -> loadOrders())
                        .show();
            } else {
                loadOrders();
            }
        } else {
            Toast.makeText(this, "Cập nhật trạng thái đơn hàng thất bại!", Toast.LENGTH_SHORT).show();
        }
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

    private String getFriendlyPaymentStatus(String paymentStatus) {
        if (paymentStatus == null) return "Chưa thanh toán";
        switch (paymentStatus) {
            case "CHO_XAC_NHAN_QR":
                return "⏳ Chờ xác nhận chuyển khoản VietQR";
            case "DA_THANH_TOAN":
                return "✔ Đã thanh toán";
            case "CHUA_THANH_TOAN":
            default:
                return "💵 Thu tiền mặt khi giao";
        }
    }
}
