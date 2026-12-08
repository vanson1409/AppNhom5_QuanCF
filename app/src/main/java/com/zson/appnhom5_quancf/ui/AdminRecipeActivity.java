package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Ingredient;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.model.RecipeItem;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminRecipeActivity extends AppCompatActivity {

    private Button btnBackRecipe, btnSaveRecipeItem;
    private ImageView imgRecipePhoto;
    private TextView tvRecipeEmoji, tvRecipeProductName, tvRecipeCategoryAndPrice, tvEmptyRecipeNotice;
    private LinearLayout containerRecipeItems;
    private Spinner spAddRecipeIngredient;
    private EditText edtAddRecipeQty;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Product currentProduct;

    private List<Ingredient> allIngredients = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ Admin mới có quyền cấu hình công thức BOM!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_recipe);
        dbHelper = new DatabaseHelper(this);

        int productId = getIntent().getIntExtra("product_id", -1);
        currentProduct = dbHelper.getProductById(productId);

        if (currentProduct == null) {
            Toast.makeText(this, "Không tìm thấy thông tin món!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        displayProductSummary();
        setupIngredientSpinner();
        setupListeners();
        loadRecipes();
    }

    private void initViews() {
        btnBackRecipe = findViewById(R.id.btnBackRecipe);
        btnSaveRecipeItem = findViewById(R.id.btnSaveRecipeItem);

        imgRecipePhoto = findViewById(R.id.imgRecipePhoto);
        tvRecipeEmoji = findViewById(R.id.tvRecipeEmoji);
        tvRecipeProductName = findViewById(R.id.tvRecipeProductName);
        tvRecipeCategoryAndPrice = findViewById(R.id.tvRecipeCategoryAndPrice);
        tvEmptyRecipeNotice = findViewById(R.id.tvEmptyRecipeNotice);

        containerRecipeItems = findViewById(R.id.containerRecipeItems);
        spAddRecipeIngredient = findViewById(R.id.spAddRecipeIngredient);
        edtAddRecipeQty = findViewById(R.id.edtAddRecipeQty);
    }

    private void displayProductSummary() {
        tvRecipeProductName.setText(currentProduct.getName());
        tvRecipeCategoryAndPrice.setText(currentProduct.getCategory() + " • " + FormatUtils.formatCurrency(currentProduct.getPrice()) + " (Định mức Size S)");
        ImageUtils.bindProductImage(this, currentProduct.getImageResName(), currentProduct.getCategory(), imgRecipePhoto, tvRecipeEmoji);
    }

    private void setupIngredientSpinner() {
        allIngredients = dbHelper.getAllIngredients();
        List<String> spinnerOptions = new ArrayList<>();
        if (allIngredients != null) {
            for (Ingredient ing : allIngredients) {
                spinnerOptions.add(ing.getName() + " (" + ing.getUnit() + ")");
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinnerOptions);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAddRecipeIngredient.setAdapter(spinnerAdapter);
    }

    private void setupListeners() {
        btnBackRecipe.setOnClickListener(v -> finish());
        btnSaveRecipeItem.setOnClickListener(v -> handleSaveRecipeItem());
    }

    private void loadRecipes() {
        containerRecipeItems.removeAllViews();
        List<RecipeItem> recipes = dbHelper.getRecipesByProductId(currentProduct.getId());

        if (recipes == null || recipes.isEmpty()) {
            tvEmptyRecipeNotice.setVisibility(View.VISIBLE);
        } else {
            tvEmptyRecipeNotice.setVisibility(View.GONE);
            for (RecipeItem recipe : recipes) {
                View itemView = LayoutInflater.from(this).inflate(R.layout.item_recipe, containerRecipeItems, false);
                TextView tvRecipeIngName = itemView.findViewById(R.id.tvRecipeIngName);
                TextView tvRecipeIngDetail = itemView.findViewById(R.id.tvRecipeIngDetail);
                Button btnRemoveRecipeItem = itemView.findViewById(R.id.btnRemoveRecipeItem);

                tvRecipeIngName.setText(recipe.getIngredientName());
                tvRecipeIngDetail.setText(String.format(Locale.getDefault(), "Định mức: %.1f %s | Tồn kho: %.1f %s",
                        recipe.getQuantityRequired(), recipe.getUnit(), recipe.getCurrentStock(), recipe.getUnit()));

                btnRemoveRecipeItem.setOnClickListener(v -> {
                    boolean success = dbHelper.deleteRecipeItem(recipe.getId());
                    if (success) {
                        Toast.makeText(this, "Đã xóa nguyên liệu khỏi công thức!", Toast.LENGTH_SHORT).show();
                        loadRecipes();
                    } else {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                });

                containerRecipeItems.addView(itemView);
            }
        }
    }

    private void handleSaveRecipeItem() {
        if (allIngredients == null || allIngredients.isEmpty()) {
            Toast.makeText(this, "Kho chưa có nguyên liệu nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIndex = spAddRecipeIngredient.getSelectedItemPosition();
        if (selectedIndex < 0 || selectedIndex >= allIngredients.size()) return;

        Ingredient selectedIng = allIngredients.get(selectedIndex);
        String qtyStr = edtAddRecipeQty.getText().toString().trim();

        if (qtyStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số lượng định mức!", Toast.LENGTH_SHORT).show();
            return;
        }

        double qtyReq = Double.parseDouble(qtyStr);
        if (qtyReq <= 0) {
            Toast.makeText(this, "Định mức phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.saveRecipeItem(currentProduct.getId(), selectedIng.getId(), qtyReq);
        if (success) {
            Toast.makeText(this, "Đã lưu công thức cho món " + currentProduct.getName() + "!", Toast.LENGTH_SHORT).show();
            edtAddRecipeQty.setText("");
            loadRecipes();
        } else {
            Toast.makeText(this, "Lưu công thức thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
}
