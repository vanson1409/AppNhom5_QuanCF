package com.zson.appnhom5_quancf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.IngredientAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Ingredient;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    private Button btnBackInventory, btnOpenStockHistory, btnAddIngredient;
    private Button btnIngFilterAll, btnIngFilterLow, btnIngFilterCoffee, btnIngFilterMilk, btnIngFilterTopping, btnIngFilterPack;
    private Button[] filterButtons;

    private TextView tvTotalIngCount, tvLowStockCount;
    private RecyclerView rvIngredients;

    private IngredientAdapter adapter;
    private List<Ingredient> ingredientList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private String selectedCategoryFilter = "ALL";

    private final String[] categories = {"Cà phê & Trà", "Sữa & Kem", "Topping & Mứt", "Bao bì & Ly"};
    private final String[] units = {"g", "ml", "cái"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isStaffOrAdmin()) {
            Toast.makeText(this, "Chỉ Nhân viên hoặc Admin mới có quyền truy cập Kho!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_inventory);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadIngredients();
    }

    private void initViews() {
        btnBackInventory = findViewById(R.id.btnBackInventory);
        btnOpenStockHistory = findViewById(R.id.btnOpenStockHistory);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);

        btnIngFilterAll = findViewById(R.id.btnIngFilterAll);
        btnIngFilterLow = findViewById(R.id.btnIngFilterLow);
        btnIngFilterCoffee = findViewById(R.id.btnIngFilterCoffee);
        btnIngFilterMilk = findViewById(R.id.btnIngFilterMilk);
        btnIngFilterTopping = findViewById(R.id.btnIngFilterTopping);
        btnIngFilterPack = findViewById(R.id.btnIngFilterPack);
        filterButtons = new Button[]{btnIngFilterAll, btnIngFilterLow, btnIngFilterCoffee, btnIngFilterMilk, btnIngFilterTopping, btnIngFilterPack};

        tvTotalIngCount = findViewById(R.id.tvTotalIngCount);
        tvLowStockCount = findViewById(R.id.tvLowStockCount);
        rvIngredients = findViewById(R.id.rvIngredients);

        if (sessionManager.isAdmin()) {
            btnAddIngredient.setVisibility(View.VISIBLE);
        } else {
            btnAddIngredient.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        rvIngredients.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IngredientAdapter(this, ingredientList, sessionManager.isAdmin(), new IngredientAdapter.OnIngredientActionListener() {
            @Override
            public void onImportStock(Ingredient ingredient) {
                showImportStockDialog(ingredient);
            }

            @Override
            public void onExportStock(Ingredient ingredient) {
                showExportStockDialog(ingredient);
            }

            @Override
            public void onEditIngredient(Ingredient ingredient) {
                showIngredientFormDialog(ingredient);
            }

            @Override
            public void onDeleteIngredient(Ingredient ingredient) {
                showDeleteIngredientDialog(ingredient);
            }
        });
        rvIngredients.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBackInventory.setOnClickListener(v -> finish());

        btnOpenStockHistory.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, StockHistoryActivity.class))
        );

        btnIngFilterAll.setOnClickListener(v -> selectFilter("ALL", btnIngFilterAll));
        btnIngFilterLow.setOnClickListener(v -> selectFilter("LOW", btnIngFilterLow));
        btnIngFilterCoffee.setOnClickListener(v -> selectFilter("Cà phê & Trà", btnIngFilterCoffee));
        btnIngFilterMilk.setOnClickListener(v -> selectFilter("Sữa & Kem", btnIngFilterMilk));
        btnIngFilterTopping.setOnClickListener(v -> selectFilter("Topping & Mứt", btnIngFilterTopping));
        btnIngFilterPack.setOnClickListener(v -> selectFilter("Bao bì & Ly", btnIngFilterPack));

        btnAddIngredient.setOnClickListener(v -> showIngredientFormDialog(null));
    }

    private void selectFilter(String filter, Button selectedBtn) {
        selectedCategoryFilter = filter;
        for (Button btn : filterButtons) {
            if (btn == selectedBtn) {
                btn.setBackgroundResource(R.drawable.bg_btn_primary);
                btn.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_btn_outline);
                btn.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            }
        }
        loadIngredients();
    }

    private void loadIngredients() {
        if ("LOW".equalsIgnoreCase(selectedCategoryFilter)) {
            ingredientList = dbHelper.getLowStockIngredients();
        } else {
            ingredientList = dbHelper.getIngredientsByCategory(selectedCategoryFilter);
        }

        if (adapter != null) {
            adapter.updateList(ingredientList);
        }

        // Summary Counts
        int totalCount = dbHelper.getAllIngredients().size();
        int lowCount = dbHelper.getLowStockCount();

        tvTotalIngCount.setText(totalCount + " vật tư");
        tvLowStockCount.setText(lowCount + " mặt hàng");
    }

    private void showImportStockDialog(Ingredient ing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_stock_import, null);

        TextView tvImportIngName = dialogView.findViewById(R.id.tvImportIngName);
        EditText edtImportQty = dialogView.findViewById(R.id.edtImportQty);
        EditText edtImportTotalCost = dialogView.findViewById(R.id.edtImportTotalCost);
        EditText edtImportNote = dialogView.findViewById(R.id.edtImportNote);

        tvImportIngName.setText("Vật tư: " + ing.getName() + " (" + ing.getUnit() + ")");

        builder.setView(dialogView);
        builder.setPositiveButton("Xác nhận nhập kho", (dialog, which) -> {
            String qtyStr = edtImportQty.getText().toString().trim();
            String costStr = edtImportTotalCost.getText().toString().trim();
            String note = edtImportNote.getText().toString().trim();

            if (qtyStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số lượng!", Toast.LENGTH_SHORT).show();
                return;
            }

            double qty = Double.parseDouble(qtyStr);
            int totalCost = costStr.isEmpty() ? (int) (qty * ing.getUnitCost()) : Integer.parseInt(costStr);

            boolean success = dbHelper.importStock(ing.getId(), qty, totalCost, note, sessionManager.getUserId());
            if (success) {
                Toast.makeText(this, "Nhập kho " + ing.getName() + " thành công!", Toast.LENGTH_SHORT).show();
                loadIngredients();
            } else {
                Toast.makeText(this, "Nhập kho thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showExportStockDialog(Ingredient ing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_stock_export, null);

        TextView tvExportIngName = dialogView.findViewById(R.id.tvExportIngName);
        EditText edtExportQty = dialogView.findViewById(R.id.edtExportQty);
        EditText edtExportNote = dialogView.findViewById(R.id.edtExportNote);

        tvExportIngName.setText("Vật tư: " + ing.getName() + " • Tồn kho: " + ing.getStockQuantity() + " " + ing.getUnit());

        builder.setView(dialogView);
        builder.setPositiveButton("Báo xuất hủy", (dialog, which) -> {
            String qtyStr = edtExportQty.getText().toString().trim();
            String note = edtExportNote.getText().toString().trim();

            if (qtyStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số lượng xuất hủy!", Toast.LENGTH_SHORT).show();
                return;
            }

            double qty = Double.parseDouble(qtyStr);
            if (qty > ing.getStockQuantity()) {
                Toast.makeText(this, "Số lượng xuất hủy lớn hơn tồn kho hiện tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.exportManualStock(ing.getId(), qty, note, sessionManager.getUserId());
            if (success) {
                Toast.makeText(this, "Báo xuất hủy " + ing.getName() + " thành công!", Toast.LENGTH_SHORT).show();
                loadIngredients();
            } else {
                Toast.makeText(this, "Xuất hủy thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showIngredientFormDialog(Ingredient ingToEdit) {
        boolean isEdit = ingToEdit != null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_ingredient_form, null);

        TextView tvIngFormTitle = dialogView.findViewById(R.id.tvIngFormTitle);
        EditText edtIngName = dialogView.findViewById(R.id.edtIngName);
        Spinner spIngCategory = dialogView.findViewById(R.id.spIngCategory);
        Spinner spIngUnit = dialogView.findViewById(R.id.spIngUnit);
        EditText edtIngStockQty = dialogView.findViewById(R.id.edtIngStockQty);
        EditText edtIngMinStock = dialogView.findViewById(R.id.edtIngMinStock);
        EditText edtIngUnitCost = dialogView.findViewById(R.id.edtIngUnitCost);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spIngCategory.setAdapter(catAdapter);

        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spIngUnit.setAdapter(unitAdapter);

        if (isEdit) {
            tvIngFormTitle.setText("Sửa vật tư kho");
            edtIngName.setText(ingToEdit.getName());
            edtIngStockQty.setText(String.valueOf(ingToEdit.getStockQuantity()));
            edtIngMinStock.setText(String.valueOf(ingToEdit.getMinStock()));
            edtIngUnitCost.setText(String.valueOf(ingToEdit.getUnitCost()));

            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(ingToEdit.getCategory())) {
                    spIngCategory.setSelection(i);
                    break;
                }
            }

            for (int j = 0; j < units.length; j++) {
                if (units[j].equalsIgnoreCase(ingToEdit.getUnit())) {
                    spIngUnit.setSelection(j);
                    break;
                }
            }
        } else {
            tvIngFormTitle.setText("Thêm vật tư mới");
        }

        builder.setView(dialogView);
        builder.setPositiveButton(isEdit ? "Lưu thay đổi" : "Thêm mới", (dialog, which) -> {
            String name = edtIngName.getText().toString().trim();
            String category = spIngCategory.getSelectedItem() != null ? spIngCategory.getSelectedItem().toString() : "Cà phê & Trà";
            String unit = spIngUnit.getSelectedItem() != null ? spIngUnit.getSelectedItem().toString() : "g";
            String stockStr = edtIngStockQty.getText().toString().trim();
            String minStockStr = edtIngMinStock.getText().toString().trim();
            String unitCostStr = edtIngUnitCost.getText().toString().trim();

            if (name.isEmpty() || stockStr.isEmpty() || minStockStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin bắt buộc!", Toast.LENGTH_SHORT).show();
                return;
            }

            double stockQty = Double.parseDouble(stockStr);
            double minStock = Double.parseDouble(minStockStr);
            int unitCost = unitCostStr.isEmpty() ? 0 : Integer.parseInt(unitCostStr);

            if (isEdit) {
                ingToEdit.setName(name);
                ingToEdit.setCategory(category);
                ingToEdit.setUnit(unit);
                ingToEdit.setStockQuantity(stockQty);
                ingToEdit.setMinStock(minStock);
                ingToEdit.setUnitCost(unitCost);

                int rows = dbHelper.updateIngredient(ingToEdit);
                if (rows > 0) {
                    Toast.makeText(this, "Cập nhật vật tư thành công!", Toast.LENGTH_SHORT).show();
                    loadIngredients();
                } else {
                    Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Ingredient newIng = new Ingredient(name, category, unit, stockQty, minStock, unitCost);
                long id = dbHelper.insertIngredient(newIng);
                if (id != -1) {
                    Toast.makeText(this, "Thêm vật tư mới thành công!", Toast.LENGTH_SHORT).show();
                    loadIngredients();
                } else {
                    Toast.makeText(this, "Thêm vật tư thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showDeleteIngredientDialog(Ingredient ing) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa vật tư kho")
                .setMessage("Bạn có chắc chắn muốn xóa vật tư \"" + ing.getName() + "\" khỏi kho?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int rows = dbHelper.deleteIngredient(ing.getId());
                    if (rows > 0) {
                        Toast.makeText(this, "Đã xóa vật tư thành công!", Toast.LENGTH_SHORT).show();
                        loadIngredients();
                    } else {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
