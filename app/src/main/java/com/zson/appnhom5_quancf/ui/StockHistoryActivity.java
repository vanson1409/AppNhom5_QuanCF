package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.StockTransactionAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.StockTransaction;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class StockHistoryActivity extends AppCompatActivity {

    private Button btnBackStockHistory;
    private Button btnTxFilterAll, btnTxFilterImport, btnTxFilterBrew, btnTxFilterCancel;
    private Button[] filterButtons;

    private TextView tvEmptyStockTx;
    private RecyclerView rvStockHistory;

    private StockTransactionAdapter adapter;
    private List<StockTransaction> txList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private String selectedTypeFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isStaffOrAdmin()) {
            Toast.makeText(this, "Chỉ Nhân viên hoặc Admin mới có quyền truy cập Thẻ kho!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_stock_history);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadHistory();
    }

    private void initViews() {
        btnBackStockHistory = findViewById(R.id.btnBackStockHistory);

        btnTxFilterAll = findViewById(R.id.btnTxFilterAll);
        btnTxFilterImport = findViewById(R.id.btnTxFilterImport);
        btnTxFilterBrew = findViewById(R.id.btnTxFilterBrew);
        btnTxFilterCancel = findViewById(R.id.btnTxFilterCancel);
        filterButtons = new Button[]{btnTxFilterAll, btnTxFilterImport, btnTxFilterBrew, btnTxFilterCancel};

        tvEmptyStockTx = findViewById(R.id.tvEmptyStockTx);
        rvStockHistory = findViewById(R.id.rvStockHistory);
    }

    private void setupRecyclerView() {
        rvStockHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StockTransactionAdapter(this, txList);
        rvStockHistory.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBackStockHistory.setOnClickListener(v -> finish());

        btnTxFilterAll.setOnClickListener(v -> selectFilter("ALL", btnTxFilterAll));
        btnTxFilterImport.setOnClickListener(v -> selectFilter("NHAP_KHO", btnTxFilterImport));
        btnTxFilterBrew.setOnClickListener(v -> selectFilter("XUAT_PHA_CHE", btnTxFilterBrew));
        btnTxFilterCancel.setOnClickListener(v -> selectFilter("XUAT_HUY", btnTxFilterCancel));
    }

    private void selectFilter(String filter, Button selectedBtn) {
        selectedTypeFilter = filter;
        for (Button btn : filterButtons) {
            if (btn == selectedBtn) {
                btn.setBackgroundResource(R.drawable.bg_btn_primary);
                btn.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_btn_outline);
                btn.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            }
        }
        loadHistory();
    }

    private void loadHistory() {
        txList = dbHelper.getAllStockTransactions(selectedTypeFilter);
        if (txList == null || txList.isEmpty()) {
            tvEmptyStockTx.setVisibility(View.VISIBLE);
            rvStockHistory.setVisibility(View.GONE);
        } else {
            tvEmptyStockTx.setVisibility(View.GONE);
            rvStockHistory.setVisibility(View.VISIBLE);
            if (adapter != null) {
                adapter.updateList(txList);
            }
        }
    }
}
