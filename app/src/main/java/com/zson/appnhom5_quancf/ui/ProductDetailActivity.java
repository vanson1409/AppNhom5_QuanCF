package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.utils.CartManager;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailActivity extends AppCompatActivity {

    private Button btnBackDetail, btnDetailMinus, btnDetailPlus, btnAddToCart;
    private ImageView imgDetailPhoto;
    private TextView tvDetailEmoji, tvDetailProductName, tvDetailCategory, tvDetailDescription, tvDetailBasePrice, tvDetailQuantity;
    private RadioGroup rgSize;
    private RadioButton rbSizeS, rbSizeM, rbSizeL;
    private CheckBox cbTranChau, cbThachDua, cbKemPhoMai, cbEspresso;

    private DatabaseHelper dbHelper;
    private Product currentProduct;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = new DatabaseHelper(this);

        int productId = getIntent().getIntExtra("product_id", -1);
        currentProduct = dbHelper.getProductById(productId);

        if (currentProduct == null) {
            Toast.makeText(this, "Không tìm thấy thông tin sản phẩm!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        displayProductInfo();
        setupListeners();
        updatePriceAndButton();
    }

    private void initViews() {
        btnBackDetail = findViewById(R.id.btnBackDetail);
        btnDetailMinus = findViewById(R.id.btnDetailMinus);
        btnDetailPlus = findViewById(R.id.btnDetailPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        imgDetailPhoto = findViewById(R.id.imgDetailPhoto);
        tvDetailEmoji = findViewById(R.id.tvDetailEmoji);
        tvDetailProductName = findViewById(R.id.tvDetailProductName);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailBasePrice = findViewById(R.id.tvDetailBasePrice);
        tvDetailQuantity = findViewById(R.id.tvDetailQuantity);

        rgSize = findViewById(R.id.rgSize);
        rbSizeS = findViewById(R.id.rbSizeS);
        rbSizeM = findViewById(R.id.rbSizeM);
        rbSizeL = findViewById(R.id.rbSizeL);

        cbTranChau = findViewById(R.id.cbTranChau);
        cbThachDua = findViewById(R.id.cbThachDua);
        cbKemPhoMai = findViewById(R.id.cbKemPhoMai);
        cbEspresso = findViewById(R.id.cbEspresso);
    }

    private void displayProductInfo() {
        tvDetailProductName.setText(currentProduct.getName());
        tvDetailCategory.setText("Danh mục: " + currentProduct.getCategory());
        tvDetailDescription.setText(currentProduct.getDescription());
        tvDetailBasePrice.setText("Giá gốc: " + FormatUtils.formatCurrency(currentProduct.getPrice()));
        tvDetailQuantity.setText(String.valueOf(quantity));

        ImageUtils.bindProductImage(this, currentProduct.getImageResName(), currentProduct.getCategory(), imgDetailPhoto, tvDetailEmoji);
    }

    private void setupListeners() {
        btnBackDetail.setOnClickListener(v -> finish());

        btnDetailMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvDetailQuantity.setText(String.valueOf(quantity));
                updatePriceAndButton();
            }
        });

        btnDetailPlus.setOnClickListener(v -> {
            quantity++;
            tvDetailQuantity.setText(String.valueOf(quantity));
            updatePriceAndButton();
        });

        rgSize.setOnCheckedChangeListener((group, checkedId) -> updatePriceAndButton());

        cbTranChau.setOnCheckedChangeListener((buttonView, isChecked) -> updatePriceAndButton());
        cbThachDua.setOnCheckedChangeListener((buttonView, isChecked) -> updatePriceAndButton());
        cbKemPhoMai.setOnCheckedChangeListener((buttonView, isChecked) -> updatePriceAndButton());
        cbEspresso.setOnCheckedChangeListener((buttonView, isChecked) -> updatePriceAndButton());

        btnAddToCart.setOnClickListener(v -> handleAddToCart());
    }

    private String getSelectedSize() {
        if (rbSizeM.isChecked()) return "M";
        if (rbSizeL.isChecked()) return "L";
        return "S";
    }

    private int getSizeExtraPrice() {
        if (rbSizeM.isChecked()) return 5000;
        if (rbSizeL.isChecked()) return 10000;
        return 0;
    }

    private String getSelectedToppingsString() {
        List<String> list = new ArrayList<>();
        if (cbTranChau.isChecked()) list.add("Trân châu đen");
        if (cbThachDua.isChecked()) list.add("Thạch dừa");
        if (cbKemPhoMai.isChecked()) list.add("Kem phô mai");
        if (cbEspresso.isChecked()) list.add("Shot Espresso");

        if (list.isEmpty()) return "Không";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    private int getToppingsExtraPrice() {
        int extra = 0;
        if (cbTranChau.isChecked()) extra += 5000;
        if (cbThachDua.isChecked()) extra += 5000;
        if (cbKemPhoMai.isChecked()) extra += 8000;
        if (cbEspresso.isChecked()) extra += 10000;
        return extra;
    }

    private void updatePriceAndButton() {
        if (!currentProduct.isAvailable()) {
            btnAddToCart.setText("Món này hiện đang tạm hết");
            btnAddToCart.setEnabled(false);
            return;
        }

        int basePrice = currentProduct.getPrice();
        int extraPrice = getSizeExtraPrice() + getToppingsExtraPrice();
        int unitPrice = basePrice + extraPrice;
        int totalPrice = unitPrice * quantity;

        btnAddToCart.setText("Thêm vào giỏ • " + FormatUtils.formatCurrency(totalPrice));
    }

    private void handleAddToCart() {
        String size = getSelectedSize();
        String toppings = getSelectedToppingsString();
        int extraPrice = getSizeExtraPrice() + getToppingsExtraPrice();

        CartItem item = new CartItem(currentProduct, size, toppings, extraPrice, quantity);
        CartManager.getInstance().addToCart(item);

        Toast.makeText(this, "Đã thêm " + currentProduct.getName() + " vào giỏ hàng!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
