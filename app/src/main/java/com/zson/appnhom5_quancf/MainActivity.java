package com.zson.appnhom5_quancf;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.adapter.ProductAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.ui.AdminDashboardActivity;
import com.zson.appnhom5_quancf.ui.CartActivity;
import com.zson.appnhom5_quancf.ui.LoginActivity;
import com.zson.appnhom5_quancf.ui.OrderHistoryActivity;
import com.zson.appnhom5_quancf.ui.ProductDetailActivity;
import com.zson.appnhom5_quancf.ui.StaffDashboardActivity;
import com.zson.appnhom5_quancf.utils.CartManager;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    private TextView tvGreeting, tvRole;
    private Button btnAdminDashboard, btnStaffDashboard, btnLogout;
    private EditText edtSearch;

    private Button btnCatAll, btnCatCoffee, btnCatFruitTea, btnCatMilkTea, btnCatSmoothie;
    private Button[] categoryButtons;

    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;
    private List<Product> currentProductList = new ArrayList<>();

    private Button btnMyOrders, btnViewCart;
    private String selectedCategory = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        checkNotificationPermission();

        setContentView(R.layout.activity_main);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupUserHeader();
        setupCategoryFilters();
        setupSearch();
        setupRecyclerView();
        setupBottomBar();

        loadProducts(selectedCategory);
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvRole = findViewById(R.id.tvRole);
        btnAdminDashboard = findViewById(R.id.btnAdminDashboard);
        btnStaffDashboard = findViewById(R.id.btnStaffDashboard);
        btnLogout = findViewById(R.id.btnLogout);

        edtSearch = findViewById(R.id.edtSearch);

        btnCatAll = findViewById(R.id.btnCatAll);
        btnCatCoffee = findViewById(R.id.btnCatCoffee);
        btnCatFruitTea = findViewById(R.id.btnCatFruitTea);
        btnCatMilkTea = findViewById(R.id.btnCatMilkTea);
        btnCatSmoothie = findViewById(R.id.btnCatSmoothie);
        categoryButtons = new Button[]{btnCatAll, btnCatCoffee, btnCatFruitTea, btnCatMilkTea, btnCatSmoothie};

        rvProducts = findViewById(R.id.rvProducts);
        btnMyOrders = findViewById(R.id.btnMyOrders);
        btnViewCart = findViewById(R.id.btnViewCart);
    }

    private void setupUserHeader() {
        tvGreeting.setText("Xin chào, " + sessionManager.getFullName() + "!");
        tvRole.setText(sessionManager.getRole());

        if (sessionManager.isAdmin()) {
            btnAdminDashboard.setVisibility(View.VISIBLE);
            btnAdminDashboard.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class))
            );
        } else {
            btnAdminDashboard.setVisibility(View.GONE);
        }

        if (sessionManager.isStaff()) {
            btnStaffDashboard.setVisibility(View.VISIBLE);
            btnStaffDashboard.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, StaffDashboardActivity.class))
            );
        } else {
            btnStaffDashboard.setVisibility(View.GONE);
        }

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(MainActivity.this, "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setupCategoryFilters() {
        btnCatAll.setOnClickListener(v -> selectCategory("Tất cả", btnCatAll));
        btnCatCoffee.setOnClickListener(v -> selectCategory("Cà phê", btnCatCoffee));
        btnCatFruitTea.setOnClickListener(v -> selectCategory("Trà trái cây", btnCatFruitTea));
        btnCatMilkTea.setOnClickListener(v -> selectCategory("Trà sữa", btnCatMilkTea));
        btnCatSmoothie.setOnClickListener(v -> selectCategory("Đá xay", btnCatSmoothie));
    }

    private void selectCategory(String category, Button selectedBtn) {
        selectedCategory = category;
        edtSearch.setText("");

        for (Button btn : categoryButtons) {
            if (btn == selectedBtn) {
                btn.setBackgroundResource(R.drawable.bg_btn_primary);
                btn.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_btn_outline);
                btn.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            }
        }
        loadProducts(category);
    }

    private void loadProducts(String category) {
        currentProductList = dbHelper.getProductsByCategory(category);
        if (productAdapter != null) {
            productAdapter.updateList(currentProductList);
        }
    }

    private void setupSearch() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                if (keyword.isEmpty()) {
                    loadProducts(selectedCategory);
                } else {
                    currentProductList = dbHelper.searchProducts(keyword);
                    if (productAdapter != null) {
                        productAdapter.updateList(currentProductList);
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupRecyclerView() {
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(this, currentProductList, product -> {
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId());
            startActivity(intent);
        });
        rvProducts.setAdapter(productAdapter);
    }

    private void setupBottomBar() {
        btnMyOrders.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, OrderHistoryActivity.class))
        );

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CartActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartSummary();
        loadProducts(selectedCategory);
    }

    private void updateCartSummary() {
        CartManager cartManager = CartManager.getInstance();
        int itemCount = cartManager.getItemCount();
        int totalAmount = cartManager.getFinalTotal();
        btnViewCart.setText("🛒 Giỏ hàng (" + itemCount + ") • " + FormatUtils.formatCurrency(totalAmount));
    }
}
