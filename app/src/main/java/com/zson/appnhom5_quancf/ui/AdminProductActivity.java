package com.zson.appnhom5_quancf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.AdminProductAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class AdminProductActivity extends AppCompatActivity {

    private Button btnBackAdminProduct, btnAddProduct;
    private RecyclerView rvAdminProducts;

    private AdminProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    private ActivityResultLauncher<String> pickImageLauncher;
    private String currentSelectedImagePath = "";
    private String currentSelectedCategory = "Cà phê";
    private ImageView currentDialogImgPreview;
    private TextView currentDialogTvPlaceholder;

    private final String[] categories = {"Cà phê", "Trà trái cây", "Trà sữa", "Đá xay"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register ActivityResultLauncher in onCreate BEFORE any dialog shows
        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                String savedPath = ImageUtils.saveUriToInternalStorage(AdminProductActivity.this, uri);
                if (savedPath != null && !savedPath.trim().isEmpty()) {
                    currentSelectedImagePath = savedPath.trim();
                    if (currentDialogImgPreview != null && currentDialogTvPlaceholder != null) {
                        ImageUtils.bindProductImage(AdminProductActivity.this, currentSelectedImagePath, currentSelectedCategory, currentDialogImgPreview, currentDialogTvPlaceholder);
                    }
                }
            }
        });

        setContentView(R.layout.activity_admin_product);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadProducts();
    }

    private void initViews() {
        btnBackAdminProduct = findViewById(R.id.btnBackAdminProduct);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        rvAdminProducts = findViewById(R.id.rvAdminProducts);
    }

    private void setupRecyclerView() {
        rvAdminProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this, productList, new AdminProductAdapter.OnAdminProductActionListener() {
            @Override
            public void onEditProduct(Product product) {
                showProductDialog(product);
            }

            @Override
            public void onDeleteProduct(Product product) {
                showDeleteConfirmDialog(product);
            }

            @Override
            public void onManageRecipe(Product product) {
                Intent intent = new Intent(AdminProductActivity.this, AdminRecipeActivity.class);
                intent.putExtra("product_id", product.getId());
                startActivity(intent);
            }
        });
        rvAdminProducts.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBackAdminProduct.setOnClickListener(v -> finish());
        btnAddProduct.setOnClickListener(v -> showProductDialog(null));
    }

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
        if (adapter != null) {
            adapter.updateList(productList);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void showProductDialog(Product productToEdit) {
        boolean isEdit = productToEdit != null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_product_form, null);

        TextView tvFormTitle = dialogView.findViewById(R.id.tvFormTitle);
        EditText edtFormName = dialogView.findViewById(R.id.edtFormName);
        Spinner spFormCategory = dialogView.findViewById(R.id.spFormCategory);
        EditText edtFormPrice = dialogView.findViewById(R.id.edtFormPrice);
        EditText edtFormDescription = dialogView.findViewById(R.id.edtFormDescription);

        ImageView imgFormPreview = dialogView.findViewById(R.id.imgFormPreview);
        TextView tvFormEmojiPlaceholder = dialogView.findViewById(R.id.tvFormEmojiPlaceholder);
        Button btnPickImage = dialogView.findViewById(R.id.btnPickImage);
        Button btnClearImage = dialogView.findViewById(R.id.btnClearImage);

        currentDialogImgPreview = imgFormPreview;
        currentDialogTvPlaceholder = tvFormEmojiPlaceholder;

        if (isEdit) {
            currentSelectedImagePath = productToEdit.getImageResName() != null ? productToEdit.getImageResName() : "";
            currentSelectedCategory = productToEdit.getCategory() != null ? productToEdit.getCategory() : "Cà phê";
        } else {
            currentSelectedImagePath = "";
            currentSelectedCategory = "Cà phê";
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFormCategory.setAdapter(spinnerAdapter);

        spFormCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSelectedCategory = categories[position];
                ImageUtils.bindProductImage(AdminProductActivity.this, currentSelectedImagePath, currentSelectedCategory, currentDialogImgPreview, currentDialogTvPlaceholder);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        if (isEdit) {
            tvFormTitle.setText("Sửa thông tin món");
            edtFormName.setText(productToEdit.getName());
            edtFormPrice.setText(String.valueOf(productToEdit.getPrice()));
            edtFormDescription.setText(productToEdit.getDescription());

            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equalsIgnoreCase(productToEdit.getCategory())) {
                    spFormCategory.setSelection(i);
                    break;
                }
            }
        } else {
            tvFormTitle.setText("Thêm món mới vào thực đơn");
        }

        ImageUtils.bindProductImage(this, currentSelectedImagePath, currentSelectedCategory, imgFormPreview, tvFormEmojiPlaceholder);

        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnClearImage.setOnClickListener(v -> {
            currentSelectedImagePath = "";
            ImageUtils.bindProductImage(this, "", currentSelectedCategory, imgFormPreview, tvFormEmojiPlaceholder);
            Toast.makeText(this, "Đã xóa chọn ảnh!", Toast.LENGTH_SHORT).show();
        });

        builder.setView(dialogView);
        builder.setPositiveButton(isEdit ? "Lưu thay đổi" : "Thêm món", (dialog, which) -> {
            String name = edtFormName.getText().toString().trim();
            String category = spFormCategory.getSelectedItem() != null ? spFormCategory.getSelectedItem().toString() : "Cà phê";
            String priceStr = edtFormPrice.getText().toString().trim();
            String description = edtFormDescription.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên món và giá bán!", Toast.LENGTH_SHORT).show();
                return;
            }

            int price = Integer.parseInt(priceStr);
            String finalImagePath = (currentSelectedImagePath != null && !currentSelectedImagePath.trim().isEmpty())
                    ? currentSelectedImagePath.trim()
                    : getImageResByCategory(category);

            if (isEdit) {
                productToEdit.setName(name);
                productToEdit.setCategory(category);
                productToEdit.setPrice(price);
                productToEdit.setDescription(description);
                productToEdit.setImageResName(finalImagePath);

                int rows = dbHelper.updateProduct(productToEdit);
                if (rows > 0) {
                    Toast.makeText(this, "Cập nhật sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Product newProduct = new Product(name, category, price, description, finalImagePath);
                long id = dbHelper.insertProduct(newProduct);
                if (id != -1) {
                    Toast.makeText(this, "Thêm sản phẩm mới thành công!", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(this, "Thêm sản phẩm thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showDeleteConfirmDialog(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa món")
                .setMessage("Bạn có chắc chắn muốn xóa món \"" + product.getName() + "\" khỏi thực đơn?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int rows = dbHelper.deleteProduct(product.getId());
                    if (rows > 0) {
                        Toast.makeText(this, "Đã xóa món thành công!", Toast.LENGTH_SHORT).show();
                        loadProducts();
                    } else {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private String getImageResByCategory(String category) {
        if (category == null) return "img_ca_phe_muoi";
        switch (category.trim()) {
            case "Trà trái cây":
                return "img_tra_dao_cam_sa";
            case "Trà sữa":
                return "img_tra_sua_tc_duong_den";
            case "Đá xay":
                return "img_matcha_da_xay";
            case "Cà phê":
            default:
                return "img_ca_phe_muoi";
        }
    }
}
