package com.zson.appnhom5_quancf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private Button btnBackDashboard, btnNavShifts, btnNavInventory, btnNavProducts, btnNavOrders, btnNavStats, btnNavUsers;
    private TextView tvDashTotalRevenue, tvDashTotalOrders, tvDashPendingOrders, tvDashTotalProducts;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Quyền truy cập bị từ chối! Chỉ Admin mới được vào.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
        btnNavShifts = findViewById(R.id.btnNavShifts);
        btnNavInventory = findViewById(R.id.btnNavInventory);
        btnNavProducts = findViewById(R.id.btnNavProducts);
        btnNavOrders = findViewById(R.id.btnNavOrders);
        btnNavStats = findViewById(R.id.btnNavStats);
        btnNavUsers = findViewById(R.id.btnNavUsers);

        tvDashTotalRevenue = findViewById(R.id.tvDashTotalRevenue);
        tvDashTotalOrders = findViewById(R.id.tvDashTotalOrders);
        tvDashPendingOrders = findViewById(R.id.tvDashPendingOrders);
        tvDashTotalProducts = findViewById(R.id.tvDashTotalProducts);
    }

    private void setupListeners() {
        btnBackDashboard.setOnClickListener(v -> finish());

        btnNavShifts.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, AdminShiftActivity.class))
        );

        btnNavInventory.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, InventoryActivity.class))
        );

        btnNavProducts.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, AdminProductActivity.class))
        );

        btnNavOrders.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, AdminOrderActivity.class))
        );

        btnNavStats.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, AdminStatActivity.class))
        );

        btnNavUsers.setOnClickListener(v ->
                startActivity(new Intent(AdminDashboardActivity.this, AdminUserActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        int pendingRegs = dbHelper.getPendingRegistrationCount();
        if (pendingRegs > 0) {
            btnNavShifts.setText("🗓️ Điều phối Xếp ca & Lương (" + pendingRegs + " chờ duyệt)");
        } else {
            btnNavShifts.setText("🗓️ Điều phối Xếp ca, Chấm công & Bảng lương");
        }

        int totalRevenue = dbHelper.getTotalRevenue();
        tvDashTotalRevenue.setText(FormatUtils.formatCurrency(totalRevenue));

        List<Order> allOrders = dbHelper.getAllOrders();
        int orderCount = allOrders != null ? allOrders.size() : 0;
        tvDashTotalOrders.setText(orderCount + " đơn");

        int pendingCount = 0;
        if (allOrders != null) {
            for (Order o : allOrders) {
                if ("CHO_DUYET".equalsIgnoreCase(o.getStatus()) || "DANG_PHA".equalsIgnoreCase(o.getStatus())) {
                    pendingCount++;
                }
            }
        }
        tvDashPendingOrders.setText(pendingCount + " đơn");

        int productCount = dbHelper.getAllProducts().size();
        tvDashTotalProducts.setText(productCount + " món");
    }
}
