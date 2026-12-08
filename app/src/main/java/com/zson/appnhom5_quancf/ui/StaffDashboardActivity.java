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
import com.zson.appnhom5_quancf.model.ShiftLog;
import com.zson.appnhom5_quancf.model.WorkSchedule;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.List;

public class StaffDashboardActivity extends AppCompatActivity {

    private Button btnBackStaffDash, btnStaffShiftCenter, btnStaffVerifyOrders, btnStaffInventory, btnStaffManageProducts;
    private TextView tvStaffGreeting, tvStaffActiveShiftStatus, tvStaffPendingQrCount, tvStaffMakingCount, tvStaffLowStockCount;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isStaffOrAdmin()) {
            Toast.makeText(this, "Chỉ Nhân viên hoặc Admin mới có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_staff_dashboard);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBackStaffDash = findViewById(R.id.btnBackStaffDash);
        btnStaffShiftCenter = findViewById(R.id.btnStaffShiftCenter);
        btnStaffVerifyOrders = findViewById(R.id.btnStaffVerifyOrders);
        btnStaffInventory = findViewById(R.id.btnStaffInventory);
        btnStaffManageProducts = findViewById(R.id.btnStaffManageProducts);

        tvStaffGreeting = findViewById(R.id.tvStaffGreeting);
        tvStaffActiveShiftStatus = findViewById(R.id.tvStaffActiveShiftStatus);
        tvStaffPendingQrCount = findViewById(R.id.tvStaffPendingQrCount);
        tvStaffMakingCount = findViewById(R.id.tvStaffMakingCount);
        tvStaffLowStockCount = findViewById(R.id.tvStaffLowStockCount);

        tvStaffGreeting.setText("Xin chào, " + sessionManager.getFullName() + "!");
    }

    private void setupListeners() {
        btnBackStaffDash.setOnClickListener(v -> finish());

        btnStaffShiftCenter.setOnClickListener(v ->
                startActivity(new Intent(StaffDashboardActivity.this, StaffShiftActivity.class))
        );

        btnStaffVerifyOrders.setOnClickListener(v ->
                startActivity(new Intent(StaffDashboardActivity.this, AdminOrderActivity.class))
        );

        btnStaffInventory.setOnClickListener(v ->
                startActivity(new Intent(StaffDashboardActivity.this, InventoryActivity.class))
        );

        btnStaffManageProducts.setOnClickListener(v ->
                startActivity(new Intent(StaffDashboardActivity.this, StaffProductActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStaffStats();
    }

    private void refreshStaffStats() {
        ShiftLog activeLog = dbHelper.getActiveShiftByStaff(sessionManager.getUserId());
        if (activeLog != null) {
            tvStaffActiveShiftStatus.setText("🟢 Trạng thái: Đang trực " + WorkSchedule.getShiftLabel(activeLog.getShiftCode()));
        } else {
            tvStaffActiveShiftStatus.setText("⚪ Trạng thái: Chưa vào ca trực");
        }

        List<Order> orders = dbHelper.getAllOrders();
        int pendingQr = 0;
        int makingCount = 0;

        if (orders != null) {
            for (Order o : orders) {
                if ("CHO_XAC_NHAN_QR".equalsIgnoreCase(o.getPaymentStatus())) {
                    pendingQr++;
                }
                if ("DANG_PHA".equalsIgnoreCase(o.getStatus())) {
                    makingCount++;
                }
            }
        }

        int lowStockCount = dbHelper.getLowStockCount();

        tvStaffPendingQrCount.setText(pendingQr + " đơn");
        tvStaffMakingCount.setText(makingCount + " đơn");
        tvStaffLowStockCount.setText(lowStockCount + " vật tư");
    }
}
