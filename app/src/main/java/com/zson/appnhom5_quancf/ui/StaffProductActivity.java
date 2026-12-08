package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.StaffProductAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class StaffProductActivity extends AppCompatActivity {

    private Button btnBackStaffProduct;
    private RecyclerView rvStaffProducts;

    private StaffProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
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

        setContentView(R.layout.activity_staff_product);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        loadProducts();
    }

    private void initViews() {
        btnBackStaffProduct = findViewById(R.id.btnBackStaffProduct);
        rvStaffProducts = findViewById(R.id.rvStaffProducts);

        btnBackStaffProduct.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        rvStaffProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StaffProductAdapter(this, productList, (product, isAvailable) -> {
            boolean success = dbHelper.updateProductAvailability(product.getId(), isAvailable);
            if (success) {
                String status = isAvailable ? "Còn hàng" : "Tạm hết";
                Toast.makeText(this, "Đã cập nhật món \"" + product.getName() + "\" sang [" + status + "]", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });
        rvStaffProducts.setAdapter(adapter);
    }

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
        if (adapter != null) {
            adapter.updateList(productList);
        }
    }
}
