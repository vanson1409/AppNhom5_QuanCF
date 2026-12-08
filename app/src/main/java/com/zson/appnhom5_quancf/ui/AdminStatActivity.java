package com.zson.appnhom5_quancf.ui;

import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.StatAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Ingredient;
import com.zson.appnhom5_quancf.model.StaffPayroll;
import com.zson.appnhom5_quancf.model.StatItem;
import com.zson.appnhom5_quancf.utils.FormatUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminStatActivity extends AppCompatActivity {

    private Button btnBackAdminStat, btnStatByProduct, btnStatByCategory, btnExportCsv;
    private TextView tvStatTotalRevenue, tvStatImportCost, tvStatPayrollCost, tvStatNetProfit;
    private RecyclerView rvStats;

    private StatAdapter statAdapter;
    private List<StatItem> statList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    private boolean isViewByProduct = true;

    private ActivityResultLauncher<String> createCsvDocLauncher;
    private String lastGeneratedCsvContent = "";
    private String lastGeneratedFileName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register ActivityResultLauncher in onCreate BEFORE any user click
        createCsvDocLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/comma-separated-values"),
                uri -> {
                    if (uri != null) {
                        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                            if (os != null) {
                                os.write(lastGeneratedCsvContent.getBytes(StandardCharsets.UTF_8));
                                os.flush();
                                Toast.makeText(this, "Đã lưu file CSV thành công!", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Lỗi khi lưu file CSV!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        setContentView(R.layout.activity_admin_stat);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadStatData();
    }

    private void initViews() {
        btnBackAdminStat = findViewById(R.id.btnBackAdminStat);
        btnStatByProduct = findViewById(R.id.btnStatByProduct);
        btnStatByCategory = findViewById(R.id.btnStatByCategory);
        btnExportCsv = findViewById(R.id.btnExportCsv);

        tvStatTotalRevenue = findViewById(R.id.tvStatTotalRevenue);
        tvStatImportCost = findViewById(R.id.tvStatImportCost);
        tvStatPayrollCost = findViewById(R.id.tvStatPayrollCost);
        tvStatNetProfit = findViewById(R.id.tvStatNetProfit);
        rvStats = findViewById(R.id.rvStats);
    }

    private void setupRecyclerView() {
        rvStats.setLayoutManager(new LinearLayoutManager(this));
        statAdapter = new StatAdapter(this, statList, 1);
        rvStats.setAdapter(statAdapter);
    }

    private void setupListeners() {
        btnBackAdminStat.setOnClickListener(v -> finish());

        btnStatByProduct.setOnClickListener(v -> {
            isViewByProduct = true;
            btnStatByProduct.setBackgroundResource(R.drawable.bg_btn_primary);
            btnStatByProduct.setTextColor(ContextCompat.getColor(this, R.color.bg_white));

            btnStatByCategory.setBackgroundResource(R.drawable.bg_btn_outline);
            btnStatByCategory.setTextColor(ContextCompat.getColor(this, R.color.accent_green));

            loadStatData();
        });

        btnStatByCategory.setOnClickListener(v -> {
            isViewByProduct = false;
            btnStatByCategory.setBackgroundResource(R.drawable.bg_btn_primary);
            btnStatByCategory.setTextColor(ContextCompat.getColor(this, R.color.bg_white));

            btnStatByProduct.setBackgroundResource(R.drawable.bg_btn_outline);
            btnStatByProduct.setTextColor(ContextCompat.getColor(this, R.color.accent_green));

            loadStatData();
        });

        btnExportCsv.setOnClickListener(v -> handleExportCsv());
    }

    private void loadStatData() {
        int totalRevenue = dbHelper.getTotalRevenue();
        int importCost = dbHelper.getTotalImportCost();
        int payrollCost = dbHelper.getTotalPayrollCost();
        int netProfit = totalRevenue - importCost - payrollCost;

        tvStatTotalRevenue.setText(FormatUtils.formatCurrency(totalRevenue));
        tvStatImportCost.setText(FormatUtils.formatCurrency(importCost));
        if (tvStatPayrollCost != null) {
            tvStatPayrollCost.setText(FormatUtils.formatCurrency(payrollCost));
        }
        tvStatNetProfit.setText(FormatUtils.formatCurrency(netProfit));

        if (netProfit < 0) {
            tvStatNetProfit.setTextColor(ContextCompat.getColor(this, R.color.danger_red));
        } else {
            tvStatNetProfit.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
        }

        if (isViewByProduct) {
            statList = dbHelper.getRevenueByProduct();
        } else {
            statList = dbHelper.getRevenueByCategory();
        }

        int maxRevenue = 1;
        if (statList != null) {
            for (StatItem item : statList) {
                if (item.getTotalRevenue() > maxRevenue) {
                    maxRevenue = item.getTotalRevenue();
                }
            }
        }

        if (statAdapter != null) {
            statAdapter.updateData(statList, maxRevenue);
        }
    }

    private void handleExportCsv() {
        List<StatItem> productStats = dbHelper.getRevenueByProduct();
        List<StatItem> categoryStats = dbHelper.getRevenueByCategory();
        List<Ingredient> ingredients = dbHelper.getAllIngredients();
        List<StaffPayroll> payrolls = dbHelper.getStaffPayrollSummary();

        int totalRevenue = dbHelper.getTotalRevenue();
        int importCost = dbHelper.getTotalImportCost();
        int payrollCost = dbHelper.getTotalPayrollCost();
        int netProfit = totalRevenue - importCost - payrollCost;

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String readableTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        lastGeneratedFileName = "BaoCao_TaiChinh_NhanSu_Nhom5_" + timeStamp + ".csv";

        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM to prevent font encoding issues in Excel
        sb.append("\uFEFF");
        sb.append("BÁO CÁO TÀI CHÍNH KẾ TOÁN, KHO & NHÂN SỰ - QUÁN CÀ PHÊ NHÓM 5\n");
        sb.append("Thời gian xuất báo cáo: ").append(readableTime).append("\n\n");

        sb.append("--- 1. THỐNG KÊ DOANH THU THEO TỪNG MÓN ---\n");
        sb.append("STT,Tên sản phẩm,Số lượng bán (ly),Doanh thu (VND)\n");
        if (productStats != null) {
            for (int i = 0; i < productStats.size(); i++) {
                StatItem item = productStats.get(i);
                sb.append(i + 1).append(",")
                        .append("\"").append(item.getLabel()).append("\",")
                        .append(item.getTotalQuantity()).append(",")
                        .append(item.getTotalRevenue()).append("\n");
            }
        }

        sb.append("\n--- 2. THỐNG KÊ DOANH THU THEO DANH MỤC ---\n");
        sb.append("STT,Tên danh mục,Số lượng bán (ly),Doanh thu (VND)\n");
        if (categoryStats != null) {
            for (int i = 0; i < categoryStats.size(); i++) {
                StatItem item = categoryStats.get(i);
                sb.append(i + 1).append(",")
                        .append("\"").append(item.getLabel()).append("\",")
                        .append(item.getTotalQuantity()).append(",")
                        .append(item.getTotalRevenue()).append("\n");
            }
        }

        sb.append("\n--- 3. BÁO CÁO TỒN KHO NGUYÊN VẬT LIỆU HIỆN TẠI ---\n");
        sb.append("STT,Tên vật tư,Nhóm vật tư,Tồn kho hiện tại,Đơn vị tính,Định mức tối thiểu,Đơn giá vốn (VND)\n");
        if (ingredients != null) {
            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ing = ingredients.get(i);
                sb.append(i + 1).append(",")
                        .append("\"").append(ing.getName()).append("\",")
                        .append("\"").append(ing.getCategory()).append("\",")
                        .append(String.format(Locale.getDefault(), "%.1f", ing.getStockQuantity())).append(",")
                        .append(ing.getUnit()).append(",")
                        .append(String.format(Locale.getDefault(), "%.1f", ing.getMinStock())).append(",")
                        .append(ing.getUnitCost()).append("\n");
            }
        }

        sb.append("\n--- 4. BÁO CÁO BẢNG LƯƠNG & GIỜ CÔNG NHÂN VIÊN ---\n");
        sb.append("STT,Tên nhân viên,Tên đăng nhập,Mức lương/giờ (VND),Số ca đã chốt,Tổng giờ làm (h),Số lần đi trễ,Tổng lương tích lũy (VND)\n");
        if (payrolls != null) {
            for (int i = 0; i < payrolls.size(); i++) {
                StaffPayroll p = payrolls.get(i);
                sb.append(i + 1).append(",")
                        .append("\"").append(p.getFullName()).append("\",")
                        .append("\"").append(p.getUsername()).append("\",")
                        .append(p.getHourlyRate()).append(",")
                        .append(p.getTotalShifts()).append(",")
                        .append(String.format(Locale.getDefault(), "%.1f", p.getTotalHours())).append(",")
                        .append(p.getLateCount()).append(",")
                        .append(p.getTotalWage()).append("\n");
            }
        }

        sb.append("\n--- 5. TỔNG KẾT TÀI CHÍNH & LỢI NHUẬN RÒNG ---\n");
        sb.append("Tổng Doanh thu bán nước (VND):,").append(totalRevenue).append("\n");
        sb.append("Tổng Chi phí nhập kho (VND):,").append(importCost).append("\n");
        sb.append("Tổng Chi phí lương nhân viên (VND):,").append(payrollCost).append("\n");
        sb.append("LỢI NHUẬN RÒNG (Doanh thu - Kho - Lương):,").append(netProfit).append("\n");

        lastGeneratedCsvContent = sb.toString();

        String savedLocation = saveCsvSafely(lastGeneratedFileName, lastGeneratedCsvContent);
        if (savedLocation != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Xuất báo cáo tài chính & kho thành công!")
                    .setMessage("File CSV đã được xuất thành công!\n\n📄 Tên file: " + lastGeneratedFileName + "\n📍 Vị trí lưu: " + savedLocation + "\n\nBạn có thể mở file bằng Microsoft Excel hoặc Google Sheets để xem báo cáo chi tiết.")
                    .setPositiveButton("Đã hiểu", (dialog, which) -> dialog.dismiss())
                    .setNeutralButton("📂 Chọn nơi lưu khác", (dialog, which) -> {
                        dialog.dismiss();
                        createCsvDocLauncher.launch(lastGeneratedFileName);
                    })
                    .show();
        } else {
            Toast.makeText(this, "Có lỗi xảy ra khi xuất file CSV!", Toast.LENGTH_SHORT).show();
        }
    }

    private String saveCsvSafely(String fileName, String content) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/comma-separated-values");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);

                Uri itemUri = getContentResolver().insert(collection, values);

                if (itemUri == null) {
                    ContentValues retryValues = new ContentValues();
                    retryValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    retryValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/");
                    retryValues.put(MediaStore.MediaColumns.IS_PENDING, 1);
                    itemUri = getContentResolver().insert(collection, retryValues);
                }

                if (itemUri != null) {
                    try (OutputStream os = getContentResolver().openOutputStream(itemUri)) {
                        if (os != null) {
                            os.write(content.getBytes(StandardCharsets.UTF_8));
                            os.flush();

                            ContentValues updateValues = new ContentValues();
                            updateValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                            getContentResolver().update(itemUri, updateValues, null, null);

                            return "Thư mục Tải xuống (Downloads/" + fileName + ")";
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            try {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (downloadsDir != null) {
                    if (!downloadsDir.exists()) downloadsDir.mkdirs();
                    File file = new File(downloadsDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(content.getBytes(StandardCharsets.UTF_8));
                        fos.flush();
                        return "Thư mục Tải xuống (Downloads/" + fileName + ")";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        try {
            File fallbackDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (fallbackDir != null) {
                if (!fallbackDir.exists()) {
                    fallbackDir.mkdirs();
                }
                File file = new File(fallbackDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(content.getBytes(StandardCharsets.UTF_8));
                    fos.flush();
                    return "Bộ nhớ ứng dụng (" + file.getAbsolutePath() + ")";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
