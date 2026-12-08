package com.zson.appnhom5_quancf.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.CartAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.utils.CartManager;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.NotificationHelper;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartActivity extends AppCompatActivity {

    private Button btnBackCart, btnApplyDiscount, btnConfirmOrder;
    private TextView tvEmptyCart, tvSubtotal, tvDiscountAmount, tvFinalTotal;
    private EditText edtDiscountCode;
    private RadioGroup rgPaymentMethod;
    private RadioButton rbCash;
    private RecyclerView rvCartItems;

    private CartAdapter cartAdapter;
    private CartManager cartManager;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = CartManager.getInstance();
        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        updateSummary();
    }

    private void initViews() {
        btnBackCart = findViewById(R.id.btnBackCart);
        btnApplyDiscount = findViewById(R.id.btnApplyDiscount);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);

        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);
        tvFinalTotal = findViewById(R.id.tvFinalTotal);

        edtDiscountCode = findViewById(R.id.edtDiscountCode);
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        rbCash = findViewById(R.id.rbCash);
        rvCartItems = findViewById(R.id.rvCartItems);
    }

    private void setupRecyclerView() {
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, cartManager.getCartItems(), new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(int position, int newQuantity) {
                cartManager.updateQuantity(position, newQuantity);
                cartAdapter.notifyDataSetChanged();
                updateSummary();
            }

            @Override
            public void onItemDeleted(int position) {
                cartManager.removeFromCart(position);
                cartAdapter.notifyItemRemoved(position);
                cartAdapter.notifyItemRangeChanged(position, cartManager.getCartItems().size());
                updateSummary();
            }
        });
        rvCartItems.setAdapter(cartAdapter);
    }

    private void setupListeners() {
        btnBackCart.setOnClickListener(v -> finish());

        btnApplyDiscount.setOnClickListener(v -> {
            String code = edtDiscountCode.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã giảm giá!", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = cartManager.applyDiscountCode(code);
            if (success) {
                Toast.makeText(this, "Áp dụng mã giảm giá thành công!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Mã giảm giá không hợp lệ!", Toast.LENGTH_SHORT).show();
            }
            updateSummary();
        });

        btnConfirmOrder.setOnClickListener(v -> handleConfirmOrder());
    }

    private void updateSummary() {
        List<CartItem> items = cartManager.getCartItems();
        if (items.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
        }

        int subtotal = cartManager.getSubtotal();
        int discount = cartManager.getDiscountAmount();
        int finalTotal = cartManager.getFinalTotal();

        tvSubtotal.setText(FormatUtils.formatCurrency(subtotal));
        tvDiscountAmount.setText("-" + FormatUtils.formatCurrency(discount));
        tvFinalTotal.setText(FormatUtils.formatCurrency(finalTotal));
    }

    private void handleConfirmOrder() {
        List<CartItem> items = cartManager.getCartItems();
        if (items.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng đang trống! Vui lòng chọn món trước.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isCash = rbCash.isChecked();

        if (isCash) {
            processSaveOrder("Tiền mặt");
        } else {
            showVietQRDialog();
        }
    }

    private void processSaveOrder(String paymentMethod) {
        int userId = sessionManager.getUserId();
        String customerName = sessionManager.getFullName();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        int subtotal = cartManager.getSubtotal();
        int discount = cartManager.getDiscountAmount();
        int finalTotal = cartManager.getFinalTotal();

        String paymentStatus = "Chuyển khoản VietQR".equalsIgnoreCase(paymentMethod)
                ? "CHO_XAC_NHAN_QR" : "CHUA_THANH_TOAN";

        Order order = new Order(userId, customerName, currentDate, subtotal, discount, finalTotal, paymentMethod, "CHO_DUYET", paymentStatus);
        long orderId = dbHelper.insertOrder(order, cartManager.getCartItems());

        if (orderId != -1) {
            NotificationHelper.sendOrderStatusNotification(this, (int) orderId, "Chờ duyệt");
            cartManager.clearCart();
            Toast.makeText(this, "Đặt hàng thành công! Mã đơn #" + orderId, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(CartActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Có lỗi xảy ra khi lưu đơn hàng!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showVietQRDialog() {
        int finalTotal = cartManager.getFinalTotal();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thanh toán Chuyển khoản VietQR");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_vietqr_payment, null);
        TextView tvQrBankInfo = dialogView.findViewById(R.id.tvQrBankInfo);
        TextView tvQrAmount = dialogView.findViewById(R.id.tvQrAmount);
        TextView tvQrNote = dialogView.findViewById(R.id.tvQrNote);
        ImageView imgQrCode = dialogView.findViewById(R.id.imgQrCode);

        tvQrBankInfo.setText("Ngân hàng: MBBank\nSTK: 9999888899\nChủ TK: QUAN CF NHOM 5");
        tvQrAmount.setText("Số tiền: " + FormatUtils.formatCurrency(finalTotal));
        tvQrNote.setText("Nội dung: NHOM5 THANHTOAN");

        builder.setView(dialogView);

        // Fetch VietQR image in background thread
        String qrUrl = "https://img.vietqr.io/image/MB-9999888899-compact2.png?amount=" + finalTotal + "&addInfo=NHOM5%20THANHTOAN";
        loadQrImage(qrUrl, imgQrCode);

        builder.setPositiveButton("Tôi đã chuyển khoản", (dialog, which) -> processSaveOrder("Chuyển khoản VietQR"));
        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void loadQrImage(String stringUrl, ImageView imageView) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            Bitmap bitmap = null;
            try {
                URL url = new URL(stringUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                InputStream input = connection.getInputStream();
                bitmap = BitmapFactory.decodeStream(input);
            } catch (Exception e) {
                e.printStackTrace();
            }

            final Bitmap resultBitmap = bitmap;
            handler.post(() -> {
                if (resultBitmap != null) {
                    imageView.setImageBitmap(resultBitmap);
                }
            });
        });
    }
}
