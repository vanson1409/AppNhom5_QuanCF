package com.zson.appnhom5_quancf.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.zson.appnhom5_quancf.model.CartItem;
import com.zson.appnhom5_quancf.model.Ingredient;
import com.zson.appnhom5_quancf.model.Order;
import com.zson.appnhom5_quancf.model.Product;
import com.zson.appnhom5_quancf.model.RecipeItem;
import com.zson.appnhom5_quancf.model.ShiftLog;
import com.zson.appnhom5_quancf.model.ShiftRegistration;
import com.zson.appnhom5_quancf.model.StaffPayroll;
import com.zson.appnhom5_quancf.model.StatItem;
import com.zson.appnhom5_quancf.model.StockTransaction;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.model.WorkSchedule;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuanCF_Nhom5.db";
    private static final int DATABASE_VERSION = 5;

    // Table names
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_PRODUCTS = "Products";
    public static final String TABLE_ORDERS = "Orders";
    public static final String TABLE_ORDER_DETAILS = "OrderDetails";
    public static final String TABLE_INGREDIENTS = "Ingredients";
    public static final String TABLE_PRODUCT_RECIPES = "ProductRecipes";
    public static final String TABLE_STOCK_TRANSACTIONS = "StockTransactions";
    public static final String TABLE_SHIFT_REGISTRATIONS = "ShiftRegistrations";
    public static final String TABLE_WORK_SCHEDULES = "WorkSchedules";
    public static final String TABLE_SHIFT_LOGS = "ShiftLogs";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT, " +
                "full_name TEXT, " +
                "role TEXT, " +
                "is_active INTEGER DEFAULT 1, " +
                "hourly_rate INTEGER DEFAULT 17000, " +
                "staff_level TEXT DEFAULT 'THU_VIEC')";
        db.execSQL(createUsersTable);

        // 2. Create Products Table
        String createProductsTable = "CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "price INTEGER, " +
                "description TEXT, " +
                "image_res TEXT, " +
                "is_available INTEGER DEFAULT 1)";
        db.execSQL(createProductsTable);

        // 3. Create Orders Table
        String createOrdersTable = "CREATE TABLE " + TABLE_ORDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "order_date TEXT, " +
                "total_amount INTEGER, " +
                "discount_amount INTEGER, " +
                "final_amount INTEGER, " +
                "payment_method TEXT, " +
                "status TEXT, " +
                "payment_status TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id))";
        db.execSQL(createOrdersTable);

        // 4. Create OrderDetails Table
        String createOrderDetailsTable = "CREATE TABLE " + TABLE_ORDER_DETAILS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER, " +
                "product_id INTEGER, " +
                "size TEXT, " +
                "toppings TEXT, " +
                "quantity INTEGER, " +
                "unit_price INTEGER, " +
                "FOREIGN KEY(order_id) REFERENCES " + TABLE_ORDERS + "(id), " +
                "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS + "(id))";
        db.execSQL(createOrderDetailsTable);

        // 5. Create Ingredients Table
        String createIngredientsTable = "CREATE TABLE " + TABLE_INGREDIENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "unit TEXT, " +
                "stock_quantity REAL, " +
                "min_stock REAL, " +
                "unit_cost INTEGER)";
        db.execSQL(createIngredientsTable);

        // 6. Create ProductRecipes Table (BOM)
        String createProductRecipesTable = "CREATE TABLE " + TABLE_PRODUCT_RECIPES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER, " +
                "ingredient_id INTEGER, " +
                "quantity_required REAL, " +
                "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS + "(id), " +
                "FOREIGN KEY(ingredient_id) REFERENCES " + TABLE_INGREDIENTS + "(id))";
        db.execSQL(createProductRecipesTable);

        // 7. Create StockTransactions Table
        String createStockTransactionsTable = "CREATE TABLE " + TABLE_STOCK_TRANSACTIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ingredient_id INTEGER, " +
                "type TEXT, " +
                "quantity REAL, " +
                "total_cost INTEGER, " +
                "note TEXT, " +
                "created_at TEXT, " +
                "staff_id INTEGER, " +
                "FOREIGN KEY(ingredient_id) REFERENCES " + TABLE_INGREDIENTS + "(id), " +
                "FOREIGN KEY(staff_id) REFERENCES " + TABLE_USERS + "(id))";
        db.execSQL(createStockTransactionsTable);

        // 8. Create ShiftRegistrations Table
        String createShiftRegistrationsTable = "CREATE TABLE " + TABLE_SHIFT_REGISTRATIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "staff_id INTEGER, " +
                "work_date TEXT, " +
                "shift_code TEXT, " +
                "note TEXT, " +
                "status TEXT, " +
                "created_at TEXT, " +
                "FOREIGN KEY(staff_id) REFERENCES " + TABLE_USERS + "(id))";
        db.execSQL(createShiftRegistrationsTable);

        // 9. Create WorkSchedules Table
        String createWorkSchedulesTable = "CREATE TABLE " + TABLE_WORK_SCHEDULES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "staff_id INTEGER, " +
                "work_date TEXT, " +
                "shift_code TEXT, " +
                "position_note TEXT, " +
                "FOREIGN KEY(staff_id) REFERENCES " + TABLE_USERS + "(id))";
        db.execSQL(createWorkSchedulesTable);

        // 10. Create ShiftLogs Table
        String createShiftLogsTable = "CREATE TABLE " + TABLE_SHIFT_LOGS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "staff_id INTEGER, " +
                "shift_code TEXT, " +
                "work_date TEXT, " +
                "check_in_time TEXT, " +
                "check_out_time TEXT, " +
                "attendance_status TEXT, " +
                "late_minutes INTEGER, " +
                "work_hours REAL, " +
                "opening_cash INTEGER, " +
                "cash_sales INTEGER, " +
                "closing_cash INTEGER, " +
                "cash_difference INTEGER, " +
                "wage_earned INTEGER, " +
                "note TEXT, " +
                "status TEXT, " +
                "FOREIGN KEY(staff_id) REFERENCES " + TABLE_USERS + "(id))";
        db.execSQL(createShiftLogsTable);

        // Seed Initial Data
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHIFT_LOGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORK_SCHEDULES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHIFT_REGISTRATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STOCK_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT_RECIPES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INGREDIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedData(SQLiteDatabase db) {
        // --- 1. Seed 5 Users (Preserve exact ID order 1..4 for khach orders) ---
        // ID 1
        ContentValues user1 = new ContentValues();
        user1.put("username", "admin");
        user1.put("password", "123");
        user1.put("full_name", "Quản lý Nhóm 5");
        user1.put("role", "ADMIN");
        user1.put("is_active", 1);
        user1.put("hourly_rate", 0);
        user1.put("staff_level", "QUAN_LY");
        db.insert(TABLE_USERS, null, user1);

        // ID 2
        ContentValues userNv1 = new ContentValues();
        userNv1.put("username", "nv1");
        userNv1.put("password", "123");
        userNv1.put("full_name", "Nhân viên Pha chế - Xuân Hải");
        userNv1.put("role", "STAFF");
        userNv1.put("is_active", 1);
        userNv1.put("hourly_rate", 25000);
        userNv1.put("staff_level", "LAU_NAM");
        db.insert(TABLE_USERS, null, userNv1);

        // ID 3
        ContentValues userNv2 = new ContentValues();
        userNv2.put("username", "nv2");
        userNv2.put("password", "123");
        userNv2.put("full_name", "Thu ngân - Hữu Vũ");
        userNv2.put("role", "STAFF");
        userNv2.put("is_active", 1);
        userNv2.put("hourly_rate", 21000);
        userNv2.put("staff_level", "CHINH_THUC");
        db.insert(TABLE_USERS, null, userNv2);

        // ID 4 (CRITICAL: Must be ID = 4 for customer khach so orders match)
        ContentValues userKhach = new ContentValues();
        userKhach.put("username", "khach");
        userKhach.put("password", "123");
        userKhach.put("full_name", "Phạm Trần Văn Sơn");
        userKhach.put("role", "USER");
        userKhach.put("is_active", 1);
        userKhach.put("hourly_rate", 0);
        userKhach.put("staff_level", "KHACH");
        db.insert(TABLE_USERS, null, userKhach);

        // ID 5
        ContentValues userNv3 = new ContentValues();
        userNv3.put("username", "nv3");
        userNv3.put("password", "123");
        userNv3.put("full_name", "Nhân viên mới - Minh Khôi");
        userNv3.put("role", "STAFF");
        userNv3.put("is_active", 1);
        userNv3.put("hourly_rate", 17000);
        userNv3.put("staff_level", "THU_VIEC");
        db.insert(TABLE_USERS, null, userNv3);

        // --- 2. Seed 8 Products ---
        String[][] sampleProducts = {
                {"Cà phê muối", "Cà phê", "29000", "Cà phê phin đậm đà kết hợp lớp kem muối béo ngậy.", "img_ca_phe_muoi"},
                {"Bạc xỉu", "Cà phê", "29000", "Cà phê pha với nhiều sữa tươi và sữa đặc béo ngọt.", "img_bac_xiu"},
                {"Cà phê sữa đá", "Cà phê", "25000", "Cà phê phin truyền thống hòa quyện cùng sữa đặc.", "img_ca_phe_sua_da"},
                {"Trà đào cam sả", "Trà trái cây", "35000", "Trà đào thơm mát kết hợp vị cam sả thanh thanh.", "img_tra_dao_cam_sa"},
                {"Trà mãng cầu", "Trà trái cây", "38000", "Trà trái cây chua ngọt dịu vị mãng cầu tươi.", "img_tra_mang_cau"},
                {"Trà sữa trân châu đường đen", "Trà sữa", "35000", "Trà sữa đậm đà kèm trân châu đường đen dai giòn.", "img_tra_sua_tc_duong_den"},
                {"Trà sữa khoai môn", "Trà sữa", "35000", "Vị khoai môn thơm béo tự nhiên quyện cùng trà sữa.", "img_tra_sua_khoai_mon"},
                {"Matcha đá xay", "Đá xay", "42000", "Matcha Nhật Bản đá xay phủ kem tươi béo ngậy.", "img_matcha_da_xay"}
        };

        for (String[] p : sampleProducts) {
            ContentValues values = new ContentValues();
            values.put("name", p[0]);
            values.put("category", p[1]);
            values.put("price", Integer.parseInt(p[2]));
            values.put("description", p[3]);
            values.put("image_res", p[4]);
            values.put("is_available", 1);
            db.insert(TABLE_PRODUCTS, null, values);
        }

        // --- 3. Seed 13 Ingredients ---
        Object[][] sampleIngredients = {
                {"Hạt cà phê rang xay", "Cà phê & Trà", "g", 2500.0, 500.0, 250},
                {"Hồng trà / Trà đen", "Cà phê & Trà", "g", 1200.0, 300.0, 200},
                {"Lục trà lài", "Cà phê & Trà", "g", 1000.0, 300.0, 220},
                {"Bột Matcha Nhật Bản", "Cà phê & Trà", "g", 180.0, 200.0, 600}, // Low stock!
                {"Sữa đặc có đường", "Sữa & Kem", "ml", 3000.0, 600.0, 60},
                {"Sữa tươi thanh trùng", "Sữa & Kem", "ml", 4000.0, 1000.0, 40},
                {"Bột Kem muối / Phô mai", "Sữa & Kem", "g", 800.0, 200.0, 350},
                {"Mứt Đào & Cam sả", "Topping & Mứt", "ml", 350.0, 400.0, 180}, // Low stock!
                {"Mứt Mãng cầu tươi", "Topping & Mứt", "g", 1500.0, 300.0, 150},
                {"Bột Khoai môn", "Topping & Mứt", "g", 900.0, 200.0, 250},
                {"Trân châu đen", "Topping & Mứt", "g", 2000.0, 500.0, 80},
                {"Thạch dừa", "Topping & Mứt", "g", 1500.0, 300.0, 70},
                {"Bộ Ly nhựa + Nắp + Ống hút", "Bao bì & Ly", "cái", 150.0, 30.0, 1200}
        };

        for (Object[] ing : sampleIngredients) {
            ContentValues values = new ContentValues();
            values.put("name", (String) ing[0]);
            values.put("category", (String) ing[1]);
            values.put("unit", (String) ing[2]);
            values.put("stock_quantity", (Double) ing[3]);
            values.put("min_stock", (Double) ing[4]);
            values.put("unit_cost", (Integer) ing[5]);
            db.insert(TABLE_INGREDIENTS, null, values);
        }

        // --- 4. Seed Product Recipes (BOM) ---
        addRecipeSeed(db, 1, 1, 25.0);
        addRecipeSeed(db, 1, 5, 30.0);
        addRecipeSeed(db, 1, 7, 20.0);
        addRecipeSeed(db, 1, 13, 1.0);

        addRecipeSeed(db, 2, 1, 20.0);
        addRecipeSeed(db, 2, 5, 40.0);
        addRecipeSeed(db, 2, 6, 80.0);
        addRecipeSeed(db, 2, 13, 1.0);

        addRecipeSeed(db, 3, 1, 25.0);
        addRecipeSeed(db, 3, 5, 35.0);
        addRecipeSeed(db, 3, 13, 1.0);

        addRecipeSeed(db, 4, 2, 15.0);
        addRecipeSeed(db, 4, 8, 45.0);
        addRecipeSeed(db, 4, 13, 1.0);

        addRecipeSeed(db, 5, 3, 15.0);
        addRecipeSeed(db, 5, 9, 60.0);
        addRecipeSeed(db, 5, 13, 1.0);

        addRecipeSeed(db, 6, 2, 15.0);
        addRecipeSeed(db, 6, 6, 100.0);
        addRecipeSeed(db, 6, 11, 50.0);
        addRecipeSeed(db, 6, 13, 1.0);

        addRecipeSeed(db, 7, 2, 15.0);
        addRecipeSeed(db, 7, 6, 80.0);
        addRecipeSeed(db, 7, 10, 30.0);
        addRecipeSeed(db, 7, 13, 1.0);

        addRecipeSeed(db, 8, 4, 15.0);
        addRecipeSeed(db, 8, 6, 100.0);
        addRecipeSeed(db, 8, 5, 25.0);
        addRecipeSeed(db, 8, 13, 1.0);

        // --- 5. Seed Sample Orders & Stock Transactions ---
        ContentValues o1 = new ContentValues();
        o1.put("user_id", 4);
        o1.put("order_date", "2025-02-20 09:30");
        o1.put("total_amount", 58000);
        o1.put("discount_amount", 0);
        o1.put("final_amount", 58000);
        o1.put("payment_method", "Tiền mặt");
        o1.put("status", "HOAN_THANH");
        o1.put("payment_status", "DA_THANH_TOAN");
        long orderId1 = db.insert(TABLE_ORDERS, null, o1);

        ContentValues od1_1 = new ContentValues();
        od1_1.put("order_id", orderId1);
        od1_1.put("product_id", 1);
        od1_1.put("size", "M");
        od1_1.put("toppings", "Kem muối");
        od1_1.put("quantity", 2);
        od1_1.put("unit_price", 29000);
        db.insert(TABLE_ORDER_DETAILS, null, od1_1);

        ContentValues o2 = new ContentValues();
        o2.put("user_id", 4);
        o2.put("order_date", "2025-02-20 14:15");
        o2.put("total_amount", 73000);
        o2.put("discount_amount", 5000);
        o2.put("final_amount", 68000);
        o2.put("payment_method", "Chuyển khoản");
        o2.put("status", "HOAN_THANH");
        o2.put("payment_status", "DA_THANH_TOAN");
        long orderId2 = db.insert(TABLE_ORDERS, null, o2);

        ContentValues od2_1 = new ContentValues();
        od2_1.put("order_id", orderId2);
        od2_1.put("product_id", 4);
        od2_1.put("size", "L");
        od2_1.put("toppings", "Thạch đào");
        od2_1.put("quantity", 1);
        od2_1.put("unit_price", 38000);
        db.insert(TABLE_ORDER_DETAILS, null, od2_1);

        ContentValues od2_2 = new ContentValues();
        od2_2.put("order_id", orderId2);
        od2_2.put("product_id", 6);
        od2_2.put("size", "M");
        od2_2.put("toppings", "Trân châu");
        od2_2.put("quantity", 1);
        od2_2.put("unit_price", 35000);
        db.insert(TABLE_ORDER_DETAILS, null, od2_2);

        ContentValues o3 = new ContentValues();
        o3.put("user_id", 4);
        o3.put("order_date", "2025-02-21 11:30");
        o3.put("total_amount", 70000);
        o3.put("discount_amount", 0);
        o3.put("final_amount", 70000);
        o3.put("payment_method", "Chuyển khoản VietQR");
        o3.put("status", "CHO_DUYET");
        o3.put("payment_status", "CHO_XAC_NHAN_QR");
        long orderId3 = db.insert(TABLE_ORDERS, null, o3);

        ContentValues od3_1 = new ContentValues();
        od3_1.put("order_id", orderId3);
        od3_1.put("product_id", 6);
        od3_1.put("size", "M");
        od3_1.put("toppings", "Trân châu đường đen");
        od3_1.put("quantity", 2);
        od3_1.put("unit_price", 35000);
        db.insert(TABLE_ORDER_DETAILS, null, od3_1);

        addStockTransactionSeed(db, 1, "NHAP_KHO", 2500.0, 625000, "Nhập kho Hạt cà phê đợt 1", "2025-02-15 08:00", 1);
        addStockTransactionSeed(db, 6, "NHAP_KHO", 4000.0, 160000, "Nhập Sữa tươi đợt 1", "2025-02-15 08:30", 1);
        addStockTransactionSeed(db, 1, "XUAT_PHA_CHE", 50.0, 0, "Tự động xuất pha đơn #DH1", "2025-02-20 09:30", 2);

        // --- 6. Seed Standardized WorkSchedules & Registrations ---
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        String today = sdfDate.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, -1);
        String yesterday = sdfDate.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, 2); // today + 1
        String tomorrow = sdfDate.format(cal.getTime());

        cal.add(Calendar.DAY_OF_YEAR, 1); // today + 2
        String dayAfter = sdfDate.format(cal.getTime());

        // Seed WorkSchedules for Today (Standard 2 slots: GIU_CASH and PHA_CHE)
        addWorkScheduleSeed(db, 3, today, "CA_1", "GIU_CASH");
        addWorkScheduleSeed(db, 2, today, "CA_1", "PHA_CHE");
        addWorkScheduleSeed(db, 2, today, "CA_2", "PHA_CHE"); // CA_2 today is missing GIU_CASH

        // Seed ShiftRegistrations (Pending approval)
        addShiftRegistrationSeed(db, 3, today, "CA_2", "Rảnh ca chiều, nhận được vị trí Giữ Cash", "CHO_DUYET", today + " 07:15:00");
        addShiftRegistrationSeed(db, 5, today, "CA_2", "Em nhân viên mới xin trực Ca 2", "CHO_DUYET", today + " 07:30:00");
        addShiftRegistrationSeed(db, 5, today, "CA_3", "Xin trực ca tối", "CHO_DUYET", today + " 07:45:00");
        addShiftRegistrationSeed(db, 2, tomorrow, "CA_1", "Rảnh cả buổi sáng", "CHO_DUYET", today + " 08:00:00");
        addShiftRegistrationSeed(db, 3, tomorrow, "CA_2", "Rảnh ca chiều", "CHO_DUYET", today + " 08:30:00");
        addShiftRegistrationSeed(db, 5, dayAfter, "CA_1", "Đi học chiều, trực sáng được", "CHO_DUYET", today + " 09:00:00");

        // Seed 3 Completed ShiftLogs for Yesterday matching salary tiers
        // Log 1: nv1 (Lâu năm 25k), PHA_CHE, 5.5h x 25k = 137500
        addShiftLogSeed(db, 2, "CA_1", yesterday, yesterday + " 06:28:00", yesterday + " 12:00:00", "DUNG_GIO", 0, 5.5, 0, 0, 0, 0, 137500, "[PHA_CHE] Vị trí Pha chế (Không giữ két)", "DA_KET_CA");
        // Log 2: nv2 (Chính thức 21k), GIU_CASH, 5.5h x 21k = 115500
        addShiftLogSeed(db, 3, "CA_1", yesterday, yesterday + " 06:30:00", yesterday + " 12:00:00", "DUNG_GIO", 0, 5.5, 500000, 320000, 820000, 0, 115500, "[GIU_CASH] Nạp ca đầy đủ", "DA_KET_CA");
        // Log 3: nv3 (Thử việc 17k), PHA_CHE, 5.0h x 17k = 85000, late 10m
        addShiftLogSeed(db, 5, "CA_2", yesterday, yesterday + " 12:10:00", yesterday + " 17:30:00", "DI_TRE", 10, 5.0, 0, 0, 0, 0, 85000, "[PHA_CHE] Ca 2 chiều", "DA_KET_CA");
    }

    private void addRecipeSeed(SQLiteDatabase db, int productId, int ingredientId, double qty) {
        ContentValues v = new ContentValues();
        v.put("product_id", productId);
        v.put("ingredient_id", ingredientId);
        v.put("quantity_required", qty);
        db.insert(TABLE_PRODUCT_RECIPES, null, v);
    }

    private void addStockTransactionSeed(SQLiteDatabase db, int ingredientId, String type, double qty, int cost, String note, String date, int staffId) {
        ContentValues v = new ContentValues();
        v.put("ingredient_id", ingredientId);
        v.put("type", type);
        v.put("quantity", qty);
        v.put("total_cost", cost);
        v.put("note", note);
        v.put("created_at", date);
        v.put("staff_id", staffId);
        db.insert(TABLE_STOCK_TRANSACTIONS, null, v);
    }

    private void addWorkScheduleSeed(SQLiteDatabase db, int staffId, String workDate, String shiftCode, String positionNote) {
        ContentValues v = new ContentValues();
        v.put("staff_id", staffId);
        v.put("work_date", workDate);
        v.put("shift_code", shiftCode);
        v.put("position_note", positionNote);
        db.insert(TABLE_WORK_SCHEDULES, null, v);
    }

    private void addShiftRegistrationSeed(SQLiteDatabase db, int staffId, String workDate, String shiftCode, String note, String status, String createdAt) {
        ContentValues v = new ContentValues();
        v.put("staff_id", staffId);
        v.put("work_date", workDate);
        v.put("shift_code", shiftCode);
        v.put("note", note);
        v.put("status", status);
        v.put("created_at", createdAt);
        db.insert(TABLE_SHIFT_REGISTRATIONS, null, v);
    }

    private void addShiftLogSeed(SQLiteDatabase db, int staffId, String shiftCode, String workDate, String checkIn, String checkOut, String attStatus, int lateMin, double hours, int opening, int sales, int closing, int diff, int wage, String note, String status) {
        ContentValues v = new ContentValues();
        v.put("staff_id", staffId);
        v.put("shift_code", shiftCode);
        v.put("work_date", workDate);
        v.put("check_in_time", checkIn);
        v.put("check_out_time", checkOut);
        v.put("attendance_status", attStatus);
        v.put("late_minutes", lateMin);
        v.put("work_hours", hours);
        v.put("opening_cash", opening);
        v.put("cash_sales", sales);
        v.put("closing_cash", closing);
        v.put("cash_difference", diff);
        v.put("wage_earned", wage);
        v.put("note", note);
        v.put("status", status);
        db.insert(TABLE_SHIFT_LOGS, null, v);
    }

    // =========================================================
    // 1. AUTHENTICATION & USER MANAGEMENT
    // =========================================================

    public User login(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        User user = null;
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE username = ? AND password = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{username, password})) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        }
        return user;
    }

    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT id FROM " + TABLE_USERS + " WHERE username = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean registerUser(User user) {
        if (checkUsernameExists(user.getUsername())) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());
        values.put("full_name", user.getFullName());
        values.put("role", user.getRole() != null ? user.getRole() : "USER");
        values.put("is_active", user.isActive() ? 1 : 0);
        values.put("hourly_rate", user.getHourlyRate() > 0 ? user.getHourlyRate() : ("STAFF".equalsIgnoreCase(user.getRole()) ? 17000 : 0));
        values.put("staff_level", user.getStaffLevel() != null ? user.getStaffLevel() : "THU_VIEC");

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " ORDER BY id DESC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToUser(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<User> getUsersByRole(String role) {
        if (role == null || role.isEmpty() || role.equalsIgnoreCase("ALL") || role.equalsIgnoreCase("Tất cả")) {
            return getAllUsers();
        }
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE role = ? ORDER BY id DESC";
        try (Cursor cursor = db.rawQuery(query, new String[]{role})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToUser(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        User user = null;
        String query = "SELECT * FROM " + TABLE_USERS + " WHERE id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
        }
        return user;
    }

    public boolean insertStaffOrUser(User user) {
        return registerUser(user);
    }

    public boolean updateUserRole(int userId, String newRole) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("role", newRole);
        int rows = db.update(TABLE_USERS, values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateUserActiveStatus(int userId, boolean isActive) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_active", isActive ? 1 : 0);
        int rows = db.update(TABLE_USERS, values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean resetUserPassword(int userId, String newPass) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password", newPass);
        int rows = db.update(TABLE_USERS, values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateUserHourlyRate(int userId, int hourlyRate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("hourly_rate", hourlyRate);
        int rows = db.update(TABLE_USERS, values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateStaffSalaryTier(int userId, String staffLevel, int hourlyRate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("staff_level", staffLevel);
        values.put("hourly_rate", hourlyRate);
        int rows = db.update(TABLE_USERS, values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    private User cursorToUser(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
        String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
        String fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name"));
        String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));
        boolean isActive = cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1;
        int hourlyRate = cursor.getInt(cursor.getColumnIndexOrThrow("hourly_rate"));
        String staffLevel = cursor.getString(cursor.getColumnIndexOrThrow("staff_level"));
        return new User(id, username, password, fullName, role, isActive, hourlyRate, staffLevel);
    }

    // =========================================================
    // 2. PRODUCT CRUD & AVAILABILITY
    // =========================================================

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUCTS;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Product p = cursorToProduct(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.isEmpty() || category.equalsIgnoreCase("Tất cả")) {
            return getAllProducts();
        }
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE category = ?";
        Cursor cursor = db.rawQuery(query, new String[]{category});
        if (cursor.moveToFirst()) {
            do {
                Product p = cursorToProduct(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE name LIKE ? OR description LIKE ?";
        String searchPattern = "%" + keyword + "%";
        Cursor cursor = db.rawQuery(query, new String[]{searchPattern, searchPattern});
        if (cursor.moveToFirst()) {
            do {
                Product p = cursorToProduct(cursor);
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Product getProductById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Product product = null;
        String query = "SELECT * FROM " + TABLE_PRODUCTS + " WHERE id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            product = cursorToProduct(cursor);
        }
        cursor.close();
        return product;
    }

    public long insertProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = productToContentValues(product);
        return db.insert(TABLE_PRODUCTS, null, values);
    }

    public int updateProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = productToContentValues(product);
        return db.update(TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(product.getId())});
    }

    public boolean updateProductAvailability(int productId, boolean isAvailable) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("is_available", isAvailable ? 1 : 0);
        int rows = db.update(TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(productId)});
        return rows > 0;
    }

    public int deleteProduct(int productId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_PRODUCTS, "id = ?", new String[]{String.valueOf(productId)});
    }

    private Product cursorToProduct(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
        int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
        String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
        String imageResName = cursor.getString(cursor.getColumnIndexOrThrow("image_res"));
        boolean isAvailable = cursor.getInt(cursor.getColumnIndexOrThrow("is_available")) == 1;
        return new Product(id, name, category, price, description, imageResName, isAvailable);
    }

    private ContentValues productToContentValues(Product product) {
        ContentValues values = new ContentValues();
        values.put("name", product.getName());
        values.put("category", product.getCategory());
        values.put("price", product.getPrice());
        values.put("description", product.getDescription());
        values.put("image_res", product.getImageResName());
        values.put("is_available", product.isAvailable() ? 1 : 0);
        return values;
    }

    // =========================================================
    // 3. ORDER & CART (TRANSACTIONS & PAYMENT STATUS)
    // =========================================================

    public long insertOrder(Order order, List<CartItem> cartItems) {
        SQLiteDatabase db = getWritableDatabase();
        long orderId = -1;
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("user_id", order.getUserId());
            values.put("order_date", order.getOrderDate());
            values.put("total_amount", order.getTotalAmount());
            values.put("discount_amount", order.getDiscountAmount());
            values.put("final_amount", order.getFinalAmount());
            values.put("payment_method", order.getPaymentMethod());
            values.put("status", order.getStatus() != null ? order.getStatus() : "CHO_DUYET");
            values.put("payment_status", order.getPaymentStatus() != null ? order.getPaymentStatus() : "CHUA_THANH_TOAN");

            orderId = db.insert(TABLE_ORDERS, null, values);

            if (orderId != -1 && cartItems != null) {
                for (CartItem item : cartItems) {
                    ContentValues detailValues = new ContentValues();
                    detailValues.put("order_id", orderId);
                    detailValues.put("product_id", item.getProduct() != null ? item.getProduct().getId() : 0);
                    detailValues.put("size", item.getSize());
                    detailValues.put("toppings", item.getToppings());
                    detailValues.put("quantity", item.getQuantity());
                    detailValues.put("unit_price", item.getUnitPrice());
                    db.insert(TABLE_ORDER_DETAILS, null, detailValues);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return orderId;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT o.*, u.full_name AS customer_name " +
                "FROM " + TABLE_ORDERS + " o " +
                "LEFT JOIN " + TABLE_USERS + " u ON o.user_id = u.id " +
                "ORDER BY o.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Order order = cursorToOrder(cursor);
                list.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Order> getOrdersByUserId(int userId) {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT o.*, u.full_name AS customer_name " +
                "FROM " + TABLE_ORDERS + " o " +
                "LEFT JOIN " + TABLE_USERS + " u ON o.user_id = u.id " +
                "WHERE o.user_id = ? " +
                "ORDER BY o.id DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                Order order = cursorToOrder(cursor);
                list.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Order getOrderById(int orderId) {
        SQLiteDatabase db = getReadableDatabase();
        Order order = null;
        String query = "SELECT o.*, u.full_name AS customer_name " +
                "FROM " + TABLE_ORDERS + " o " +
                "LEFT JOIN " + TABLE_USERS + " u ON o.user_id = u.id " +
                "WHERE o.id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            order = cursorToOrder(cursor);
        }
        cursor.close();
        return order;
    }

    public List<CartItem> getOrderDetailsByOrderId(int orderId) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT od.*, p.name AS p_name, p.category AS p_category, p.price AS p_price, " +
                "p.description AS p_desc, p.image_res AS p_image, p.is_available AS p_avail " +
                "FROM " + TABLE_ORDER_DETAILS + " od " +
                "INNER JOIN " + TABLE_PRODUCTS + " p ON od.product_id = p.id " +
                "WHERE od.order_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            do {
                int productId = cursor.getInt(cursor.getColumnIndexOrThrow("product_id"));
                String pName = cursor.getString(cursor.getColumnIndexOrThrow("p_name"));
                String pCategory = cursor.getString(cursor.getColumnIndexOrThrow("p_category"));
                int pPrice = cursor.getInt(cursor.getColumnIndexOrThrow("p_price"));
                String pDesc = cursor.getString(cursor.getColumnIndexOrThrow("p_desc"));
                String pImage = cursor.getString(cursor.getColumnIndexOrThrow("p_image"));
                boolean pAvail = cursor.getInt(cursor.getColumnIndexOrThrow("p_avail")) == 1;

                Product product = new Product(productId, pName, pCategory, pPrice, pDesc, pImage, pAvail);

                String size = cursor.getString(cursor.getColumnIndexOrThrow("size"));
                String toppings = cursor.getString(cursor.getColumnIndexOrThrow("toppings"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                int unitPrice = cursor.getInt(cursor.getColumnIndexOrThrow("unit_price"));
                int extraPrice = unitPrice - pPrice;

                CartItem item = new CartItem(product, size, toppings, extraPrice, quantity);
                list.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        if ("HOAN_THANH".equalsIgnoreCase(newStatus)) {
            values.put("payment_status", "DA_THANH_TOAN");
        }
        int rows = db.update(TABLE_ORDERS, values, "id = ?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }

    public boolean updateOrderPaymentStatus(int orderId, String paymentStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("payment_status", paymentStatus);
        int rows = db.update(TABLE_ORDERS, values, "id = ?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }

    private Order cursorToOrder(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        int userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id"));
        String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));
        String orderDate = cursor.getString(cursor.getColumnIndexOrThrow("order_date"));
        int totalAmount = cursor.getInt(cursor.getColumnIndexOrThrow("total_amount"));
        int discountAmount = cursor.getInt(cursor.getColumnIndexOrThrow("discount_amount"));
        int finalAmount = cursor.getInt(cursor.getColumnIndexOrThrow("final_amount"));
        String paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow("payment_method"));
        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
        String paymentStatus = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));

        return new Order(id, userId, customerName, orderDate, totalAmount, discountAmount, finalAmount, paymentMethod, status, paymentStatus);
    }

    // =========================================================
    // 4. STATISTICS & ANALYTICS
    // =========================================================

    public List<StatItem> getRevenueByProduct() {
        List<StatItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT p.name AS label, " +
                "SUM(od.quantity) AS total_qty, " +
                "SUM(od.quantity * od.unit_price) AS total_rev " +
                "FROM " + TABLE_ORDER_DETAILS + " od " +
                "INNER JOIN " + TABLE_ORDERS + " o ON od.order_id = o.id " +
                "INNER JOIN " + TABLE_PRODUCTS + " p ON od.product_id = p.id " +
                "WHERE o.status = 'HOAN_THANH' " +
                "GROUP BY p.id, p.name " +
                "ORDER BY total_rev DESC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                int totalQty = cursor.getInt(cursor.getColumnIndexOrThrow("total_qty"));
                int totalRev = cursor.getInt(cursor.getColumnIndexOrThrow("total_rev"));
                list.add(new StatItem(label, totalQty, totalRev));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<StatItem> getRevenueByCategory() {
        List<StatItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT p.category AS label, " +
                "SUM(od.quantity) AS total_qty, " +
                "SUM(od.quantity * od.unit_price) AS total_rev " +
                "FROM " + TABLE_ORDER_DETAILS + " od " +
                "INNER JOIN " + TABLE_ORDERS + " o ON od.order_id = o.id " +
                "INNER JOIN " + TABLE_PRODUCTS + " p ON od.product_id = p.id " +
                "WHERE o.status = 'HOAN_THANH' " +
                "GROUP BY p.category " +
                "ORDER BY total_rev DESC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                int totalQty = cursor.getInt(cursor.getColumnIndexOrThrow("total_qty"));
                int totalRev = cursor.getInt(cursor.getColumnIndexOrThrow("total_rev"));
                list.add(new StatItem(label, totalQty, totalRev));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getTotalRevenue() {
        SQLiteDatabase db = getReadableDatabase();
        int total = 0;
        String query = "SELECT SUM(final_amount) FROM " + TABLE_ORDERS + " WHERE status = 'HOAN_THANH'";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // =========================================================
    // 5. INVENTORY & BOM (BILL OF MATERIALS) RECIPES
    // =========================================================

    public List<Ingredient> getAllIngredients() {
        List<Ingredient> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_INGREDIENTS + " ORDER BY id ASC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToIngredient(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<Ingredient> getIngredientsByCategory(String category) {
        if (category == null || category.isEmpty() || category.equalsIgnoreCase("ALL") || category.equalsIgnoreCase("Tất cả")) {
            return getAllIngredients();
        }
        List<Ingredient> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_INGREDIENTS + " WHERE category = ? ORDER BY id ASC";
        try (Cursor cursor = db.rawQuery(query, new String[]{category})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToIngredient(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<Ingredient> getLowStockIngredients() {
        List<Ingredient> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_INGREDIENTS + " WHERE stock_quantity <= min_stock ORDER BY stock_quantity ASC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToIngredient(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getLowStockCount() {
        SQLiteDatabase db = getReadableDatabase();
        int count = 0;
        String query = "SELECT COUNT(*) FROM " + TABLE_INGREDIENTS + " WHERE stock_quantity <= min_stock";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        }
        return count;
    }

    public Ingredient getIngredientById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Ingredient ingredient = null;
        String query = "SELECT * FROM " + TABLE_INGREDIENTS + " WHERE id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                ingredient = cursorToIngredient(cursor);
            }
        }
        return ingredient;
    }

    public long insertIngredient(Ingredient ingredient) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = ingredientToContentValues(ingredient);
        long id = db.insert(TABLE_INGREDIENTS, null, values);
        syncAllProductsAvailabilityByStock();
        return id;
    }

    public int updateIngredient(Ingredient ingredient) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = ingredientToContentValues(ingredient);
        int rows = db.update(TABLE_INGREDIENTS, values, "id = ?", new String[]{String.valueOf(ingredient.getId())});
        syncAllProductsAvailabilityByStock();
        return rows;
    }

    public int deleteIngredient(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_PRODUCT_RECIPES, "ingredient_id = ?", new String[]{String.valueOf(id)});
        int rows = db.delete(TABLE_INGREDIENTS, "id = ?", new String[]{String.valueOf(id)});
        syncAllProductsAvailabilityByStock();
        return rows;
    }

    private Ingredient cursorToIngredient(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
        String unit = cursor.getString(cursor.getColumnIndexOrThrow("unit"));
        double stockQuantity = cursor.getDouble(cursor.getColumnIndexOrThrow("stock_quantity"));
        double minStock = cursor.getDouble(cursor.getColumnIndexOrThrow("min_stock"));
        int unitCost = cursor.getInt(cursor.getColumnIndexOrThrow("unit_cost"));
        return new Ingredient(id, name, category, unit, stockQuantity, minStock, unitCost);
    }

    private ContentValues ingredientToContentValues(Ingredient ingredient) {
        ContentValues values = new ContentValues();
        values.put("name", ingredient.getName());
        values.put("category", ingredient.getCategory());
        values.put("unit", ingredient.getUnit());
        values.put("stock_quantity", ingredient.getStockQuantity());
        values.put("min_stock", ingredient.getMinStock());
        values.put("unit_cost", ingredient.getUnitCost());
        return values;
    }

    // --- BOM Recipes Methods ---

    public List<RecipeItem> getRecipesByProductId(int productId) {
        List<RecipeItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT pr.id, pr.product_id, pr.ingredient_id, pr.quantity_required, " +
                "i.name AS ingredient_name, i.unit AS unit, i.stock_quantity AS current_stock " +
                "FROM " + TABLE_PRODUCT_RECIPES + " pr " +
                "INNER JOIN " + TABLE_INGREDIENTS + " i ON pr.ingredient_id = i.id " +
                "WHERE pr.product_id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(productId)})) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    int pId = cursor.getInt(cursor.getColumnIndexOrThrow("product_id"));
                    int ingId = cursor.getInt(cursor.getColumnIndexOrThrow("ingredient_id"));
                    double qtyReq = cursor.getDouble(cursor.getColumnIndexOrThrow("quantity_required"));
                    String ingName = cursor.getString(cursor.getColumnIndexOrThrow("ingredient_name"));
                    String unit = cursor.getString(cursor.getColumnIndexOrThrow("unit"));
                    double curStock = cursor.getDouble(cursor.getColumnIndexOrThrow("current_stock"));

                    list.add(new RecipeItem(id, pId, ingId, ingName, unit, qtyReq, curStock));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public boolean saveRecipeItem(int productId, int ingredientId, double quantityRequired) {
        SQLiteDatabase db = getWritableDatabase();
        String query = "SELECT id FROM " + TABLE_PRODUCT_RECIPES + " WHERE product_id = ? AND ingredient_id = ?";
        boolean exists = false;
        int existingId = -1;
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(productId), String.valueOf(ingredientId)})) {
            if (cursor.moveToFirst()) {
                exists = true;
                existingId = cursor.getInt(0);
            }
        }

        ContentValues values = new ContentValues();
        values.put("product_id", productId);
        values.put("ingredient_id", ingredientId);
        values.put("quantity_required", quantityRequired);

        boolean success;
        if (exists) {
            success = db.update(TABLE_PRODUCT_RECIPES, values, "id = ?", new String[]{String.valueOf(existingId)}) > 0;
        } else {
            success = db.insert(TABLE_PRODUCT_RECIPES, null, values) != -1;
        }

        syncAllProductsAvailabilityByStock();
        return success;
    }

    public boolean deleteRecipeItem(int recipeId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_PRODUCT_RECIPES, "id = ?", new String[]{String.valueOf(recipeId)});
        syncAllProductsAvailabilityByStock();
        return rows > 0;
    }

    // --- Manual Stock Import / Export (Transactions) ---

    public boolean importStock(int ingredientId, double addQty, int totalCost, String note, int staffId) {
        if (addQty <= 0) return false;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Ingredient currentIng = getIngredientById(ingredientId);
            if (currentIng == null) return false;

            double newStock = currentIng.getStockQuantity() + addQty;
            ContentValues values = new ContentValues();
            values.put("stock_quantity", newStock);
            if (totalCost > 0) {
                int newUnitCost = (int) (totalCost / addQty);
                values.put("unit_cost", newUnitCost);
            }
            db.update(TABLE_INGREDIENTS, values, "id = ?", new String[]{String.valueOf(ingredientId)});

            String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            ContentValues tx = new ContentValues();
            tx.put("ingredient_id", ingredientId);
            tx.put("type", "NHAP_KHO");
            tx.put("quantity", addQty);
            tx.put("total_cost", totalCost);
            tx.put("note", note != null ? note : "Nhập kho");
            tx.put("created_at", timeStamp);
            tx.put("staff_id", staffId);
            db.insert(TABLE_STOCK_TRANSACTIONS, null, tx);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        syncAllProductsAvailabilityByStock();
        return true;
    }

    public boolean exportManualStock(int ingredientId, double deductQty, String note, int staffId) {
        if (deductQty <= 0) return false;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Ingredient currentIng = getIngredientById(ingredientId);
            if (currentIng == null || currentIng.getStockQuantity() < deductQty) {
                return false; // Insufficient stock
            }

            double newStock = Math.max(0, currentIng.getStockQuantity() - deductQty);
            ContentValues values = new ContentValues();
            values.put("stock_quantity", newStock);
            db.update(TABLE_INGREDIENTS, values, "id = ?", new String[]{String.valueOf(ingredientId)});

            String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            ContentValues tx = new ContentValues();
            tx.put("ingredient_id", ingredientId);
            tx.put("type", "XUAT_HUY");
            tx.put("quantity", deductQty);
            tx.put("total_cost", 0);
            tx.put("note", note != null ? note : "Xuất hủy thủ công");
            tx.put("created_at", timeStamp);
            tx.put("staff_id", staffId);
            db.insert(TABLE_STOCK_TRANSACTIONS, null, tx);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        syncAllProductsAvailabilityByStock();
        return true;
    }

    // --- Automatic Stock Deduction on Order Completion ---

    public String deductStockForCompletedOrder(int orderId, int staffId) {
        List<CartItem> details = getOrderDetailsByOrderId(orderId);
        if (details == null || details.isEmpty()) {
            return "Không tìm thấy chi tiết đơn hàng #" + orderId;
        }

        SQLiteDatabase db = getWritableDatabase();
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        StringBuilder reportSb = new StringBuilder("Đã tự động trừ nguyên liệu cho đơn #" + orderId + ":\n");

        db.beginTransaction();
        try {
            for (CartItem cartItem : details) {
                if (cartItem.getProduct() == null) continue;

                int productId = cartItem.getProduct().getId();
                int itemQty = cartItem.getQuantity();
                String size = cartItem.getSize() != null ? cartItem.getSize().trim().toUpperCase() : "S";
                String toppings = cartItem.getToppings() != null ? cartItem.getToppings() : "";

                // Size multipliers for liquid/powder ingredients
                double sizeMultiplier = 1.0;
                if ("M".equals(size)) sizeMultiplier = 1.2;
                else if ("L".equals(size)) sizeMultiplier = 1.4;

                // 1. Deduct Base BOM Recipe
                List<RecipeItem> recipes = getRecipesByProductId(productId);
                for (RecipeItem recipe : recipes) {
                    double multiplier = "cái".equalsIgnoreCase(recipe.getUnit()) ? 1.0 : sizeMultiplier;
                    double totalDeduct = recipe.getQuantityRequired() * multiplier * itemQty;

                    Ingredient ing = getIngredientById(recipe.getIngredientId());
                    if (ing != null) {
                        double newStock = Math.max(0, ing.getStockQuantity() - totalDeduct);
                        ContentValues values = new ContentValues();
                        values.put("stock_quantity", newStock);
                        db.update(TABLE_INGREDIENTS, values, "id = ?", new String[]{String.valueOf(ing.getId())});

                        ContentValues tx = new ContentValues();
                        tx.put("ingredient_id", ing.getId());
                        tx.put("type", "XUAT_PHA_CHE");
                        tx.put("quantity", totalDeduct);
                        tx.put("total_cost", 0);
                        tx.put("note", "Tự động xuất pha đơn #DH" + orderId + " (" + cartItem.getProduct().getName() + " Size " + size + " x" + itemQty + ")");
                        tx.put("created_at", timeStamp);
                        tx.put("staff_id", staffId);
                        db.insert(TABLE_STOCK_TRANSACTIONS, null, tx);

                        reportSb.append("- ").append(ing.getName()).append(": -")
                                .append(String.format(Locale.getDefault(), "%.1f", totalDeduct))
                                .append(ing.getUnit()).append("\n");
                    }
                }

                // 2. Extra Toppings Stock Deductions
                if (toppings.contains("Trân châu")) {
                    deductExtraToppingStock(db, "Trân châu", 40.0 * itemQty, orderId, staffId, timeStamp, reportSb);
                }
                if (toppings.contains("Thạch dừa")) {
                    deductExtraToppingStock(db, "Thạch dừa", 40.0 * itemQty, orderId, staffId, timeStamp, reportSb);
                }
                if (toppings.contains("Kem phô mai")) {
                    deductExtraToppingStock(db, "Kem muối", 25.0 * itemQty, orderId, staffId, timeStamp, reportSb);
                }
                if (toppings.contains("Shot Espresso")) {
                    deductExtraToppingStock(db, "Hạt cà phê", 18.0 * itemQty, orderId, staffId, timeStamp, reportSb);
                }
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        syncAllProductsAvailabilityByStock();

        return reportSb.toString().trim();
    }

    private void deductExtraToppingStock(SQLiteDatabase db, String keyword, double amount, int orderId, int staffId, String timeStamp, StringBuilder reportSb) {
        String query = "SELECT id, name, unit, stock_quantity FROM " + TABLE_INGREDIENTS + " WHERE name LIKE ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{"%" + keyword + "%"})) {
            if (cursor.moveToFirst()) {
                int ingId = cursor.getInt(0);
                String ingName = cursor.getString(1);
                String unit = cursor.getString(2);
                double curStock = cursor.getDouble(3);

                double newStock = Math.max(0, curStock - amount);
                ContentValues values = new ContentValues();
                values.put("stock_quantity", newStock);
                db.update(TABLE_INGREDIENTS, values, "id = ?", new String[]{String.valueOf(ingId)});

                ContentValues tx = new ContentValues();
                tx.put("ingredient_id", ingId);
                tx.put("type", "XUAT_PHA_CHE");
                tx.put("quantity", amount);
                tx.put("total_cost", 0);
                tx.put("note", "Xuất Topping đơn #DH" + orderId);
                tx.put("created_at", timeStamp);
                tx.put("staff_id", staffId);
                db.insert(TABLE_STOCK_TRANSACTIONS, null, tx);

                reportSb.append("- ").append(ingName).append(" (Topping): -")
                        .append(String.format(Locale.getDefault(), "%.1f", amount))
                        .append(unit).append("\n");
            }
        }
    }

    public void syncAllProductsAvailabilityByStock() {
        List<Product> products = getAllProducts();
        SQLiteDatabase db = getWritableDatabase();

        for (Product p : products) {
            List<RecipeItem> recipes = getRecipesByProductId(p.getId());
            if (recipes == null || recipes.isEmpty()) {
                continue;
            }

            boolean canMake = true;
            for (RecipeItem recipe : recipes) {
                if (recipe.getCurrentStock() < recipe.getQuantityRequired()) {
                    canMake = false;
                    break;
                }
            }

            if (!canMake && p.isAvailable()) {
                ContentValues v = new ContentValues();
                v.put("is_available", 0);
                db.update(TABLE_PRODUCTS, v, "id = ?", new String[]{String.valueOf(p.getId())});
            } else if (canMake && !p.isAvailable()) {
                ContentValues v = new ContentValues();
                v.put("is_available", 1);
                db.update(TABLE_PRODUCTS, v, "id = ?", new String[]{String.valueOf(p.getId())});
            }
        }
    }

    // --- Stock Transactions Query & Report Methods ---

    public List<StockTransaction> getAllStockTransactions(String filterType) {
        List<StockTransaction> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query;
        String[] args = null;

        if (filterType == null || filterType.isEmpty() || filterType.equalsIgnoreCase("ALL") || filterType.equalsIgnoreCase("Tất cả")) {
            query = "SELECT st.*, i.name AS ingredient_name, i.unit AS unit, u.full_name AS staff_name " +
                    "FROM " + TABLE_STOCK_TRANSACTIONS + " st " +
                    "LEFT JOIN " + TABLE_INGREDIENTS + " i ON st.ingredient_id = i.id " +
                    "LEFT JOIN " + TABLE_USERS + " u ON st.staff_id = u.id " +
                    "ORDER BY st.id DESC";
        } else {
            query = "SELECT st.*, i.name AS ingredient_name, i.unit AS unit, u.full_name AS staff_name " +
                    "FROM " + TABLE_STOCK_TRANSACTIONS + " st " +
                    "LEFT JOIN " + TABLE_INGREDIENTS + " i ON st.ingredient_id = i.id " +
                    "LEFT JOIN " + TABLE_USERS + " u ON st.staff_id = u.id " +
                    "WHERE st.type = ? " +
                    "ORDER BY st.id DESC";
            args = new String[]{filterType};
        }

        try (Cursor cursor = db.rawQuery(query, args)) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    int ingId = cursor.getInt(cursor.getColumnIndexOrThrow("ingredient_id"));
                    String ingName = cursor.getString(cursor.getColumnIndexOrThrow("ingredient_name"));
                    String unit = cursor.getString(cursor.getColumnIndexOrThrow("unit"));
                    String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                    double qty = cursor.getDouble(cursor.getColumnIndexOrThrow("quantity"));
                    int totalCost = cursor.getInt(cursor.getColumnIndexOrThrow("total_cost"));
                    String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
                    String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
                    int staffId = cursor.getInt(cursor.getColumnIndexOrThrow("staff_id"));
                    String staffName = cursor.getString(cursor.getColumnIndexOrThrow("staff_name"));

                    list.add(new StockTransaction(id, ingId, ingName, unit, type, qty, totalCost, note, createdAt, staffId, staffName));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getTotalImportCost() {
        SQLiteDatabase db = getReadableDatabase();
        int total = 0;
        String query = "SELECT SUM(total_cost) FROM " + TABLE_STOCK_TRANSACTIONS + " WHERE type = 'NHAP_KHO'";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        }
        return total;
    }

    // =========================================================
    // 6. SHIFT REGISTRATION, SCHEDULING, CASH HANDOVER & PAYROLL
    // =========================================================

    public void saveWeeklyRegistrations(int staffId, List<String> weekDates, List<String> selectedKeys, String note) {
        SQLiteDatabase db = getWritableDatabase();
        String[] shiftCodes = {"CA_1", "CA_2", "CA_3"};
        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        db.beginTransaction();
        try {
            for (String workDate : weekDates) {
                for (String shiftCode : shiftCodes) {
                    String key = workDate + "_" + shiftCode;

                    // Check if staff is already officially scheduled in WorkSchedules for this slot
                    String querySched = "SELECT id FROM " + TABLE_WORK_SCHEDULES +
                            " WHERE staff_id = ? AND work_date = ? AND shift_code = ?";
                    boolean isScheduled = false;
                    try (Cursor cursor = db.rawQuery(querySched, new String[]{String.valueOf(staffId), workDate, shiftCode})) {
                        if (cursor.moveToFirst()) {
                            isScheduled = true;
                        }
                    }

                    if (isScheduled) {
                        continue; // Skip modifying officially scheduled shifts
                    }

                    boolean isSelected = selectedKeys != null && selectedKeys.contains(key);

                    String queryReg = "SELECT id FROM " + TABLE_SHIFT_REGISTRATIONS +
                            " WHERE staff_id = ? AND work_date = ? AND shift_code = ?";
                    int existingId = -1;
                    try (Cursor cursor = db.rawQuery(queryReg, new String[]{String.valueOf(staffId), workDate, shiftCode})) {
                        if (cursor.moveToFirst()) {
                            existingId = cursor.getInt(0);
                        }
                    }

                    if (isSelected) {
                        ContentValues values = new ContentValues();
                        values.put("staff_id", staffId);
                        values.put("work_date", workDate);
                        values.put("shift_code", shiftCode);
                        values.put("note", note != null && !note.trim().isEmpty() ? note : "Đăng ký ca rảnh tuần");
                        values.put("status", "CHO_DUYET");
                        values.put("created_at", timeStamp);

                        if (existingId != -1) {
                            db.update(TABLE_SHIFT_REGISTRATIONS, values, "id = ?", new String[]{String.valueOf(existingId)});
                        } else {
                            db.insert(TABLE_SHIFT_REGISTRATIONS, null, values);
                        }
                    } else {
                        if (existingId != -1) {
                            db.delete(TABLE_SHIFT_REGISTRATIONS, "id = ? AND status = 'CHO_DUYET'", new String[]{String.valueOf(existingId)});
                        }
                    }
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public String assignStaffToRoleSlot(String workDate, String shiftCode, String roleSlot, int staffId) {
        SQLiteDatabase db = getWritableDatabase();

        // Check if staff holds the OTHER role slot in the same date and shift
        String otherRole = "GIU_CASH".equalsIgnoreCase(roleSlot) ? "PHA_CHE" : "GIU_CASH";
        String checkOther = "SELECT id FROM " + TABLE_WORK_SCHEDULES +
                " WHERE staff_id = ? AND work_date = ? AND shift_code = ? AND position_note = ?";
        try (Cursor cursor = db.rawQuery(checkOther, new String[]{String.valueOf(staffId), workDate, shiftCode, otherRole})) {
            if (cursor.moveToFirst()) {
                return "Nhân viên này đã giữ vị trí " + ("PHA_CHE".equals(otherRole) ? "Pha chế" : "Giữ Cash") + " trong cùng ca!";
            }
        }

        db.beginTransaction();
        try {
            // Delete existing assignment for this roleSlot in this shift
            db.delete(TABLE_WORK_SCHEDULES, "work_date = ? AND shift_code = ? AND position_note = ?",
                    new String[]{workDate, shiftCode, roleSlot});

            // Insert new assignment
            ContentValues values = new ContentValues();
            values.put("staff_id", staffId);
            values.put("work_date", workDate);
            values.put("shift_code", shiftCode);
            values.put("position_note", roleSlot);
            db.insert(TABLE_WORK_SCHEDULES, null, values);

            // Update registration status to DA_XEP_CA if registration exists
            ContentValues regUpdate = new ContentValues();
            regUpdate.put("status", "DA_XEP_CA");
            db.update(TABLE_SHIFT_REGISTRATIONS, regUpdate,
                    "staff_id = ? AND work_date = ? AND shift_code = ?",
                    new String[]{String.valueOf(staffId), workDate, shiftCode});

            db.setTransactionSuccessful();
            return "OK";
        } finally {
            db.endTransaction();
        }
    }

    public void clearRoleSlot(String workDate, String shiftCode, String roleSlot) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            String query = "SELECT staff_id FROM " + TABLE_WORK_SCHEDULES +
                    " WHERE work_date = ? AND shift_code = ? AND position_note = ?";
            int assignedStaffId = -1;
            try (Cursor cursor = db.rawQuery(query, new String[]{workDate, shiftCode, roleSlot})) {
                if (cursor.moveToFirst()) {
                    assignedStaffId = cursor.getInt(0);
                }
            }

            db.delete(TABLE_WORK_SCHEDULES, "work_date = ? AND shift_code = ? AND position_note = ?",
                    new String[]{workDate, shiftCode, roleSlot});

            if (assignedStaffId != -1) {
                ContentValues regUpdate = new ContentValues();
                regUpdate.put("status", "CHO_DUYET");
                db.update(TABLE_SHIFT_REGISTRATIONS, regUpdate,
                        "staff_id = ? AND work_date = ? AND shift_code = ?",
                        new String[]{String.valueOf(assignedStaffId), workDate, shiftCode});
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public WorkSchedule getScheduleSlot(String workDate, String shiftCode, String roleSlot) {
        SQLiteDatabase db = getReadableDatabase();
        WorkSchedule sched = null;
        String query = "SELECT ws.*, u.full_name AS staff_name " +
                "FROM " + TABLE_WORK_SCHEDULES + " ws " +
                "LEFT JOIN " + TABLE_USERS + " u ON ws.staff_id = u.id " +
                "WHERE ws.work_date = ? AND ws.shift_code = ? AND ws.position_note = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{workDate, shiftCode, roleSlot})) {
            if (cursor.moveToFirst()) {
                sched = cursorToWorkSchedule(cursor);
            }
        }
        return sched;
    }

    public String getStaffScheduledRole(int staffId, String workDate, String shiftCode) {
        SQLiteDatabase db = getReadableDatabase();
        String role = null;
        String query = "SELECT position_note FROM " + TABLE_WORK_SCHEDULES +
                " WHERE staff_id = ? AND work_date = ? AND shift_code = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(staffId), workDate, shiftCode})) {
            if (cursor.moveToFirst()) {
                role = cursor.getString(0);
            }
        }
        return role;
    }

    // --- Shift Registrations ---

    public boolean registerShiftAvailability(int staffId, String workDate, String shiftCode, String note) {
        SQLiteDatabase db = getWritableDatabase();

        String queryReg = "SELECT id, status FROM " + TABLE_SHIFT_REGISTRATIONS +
                " WHERE staff_id = ? AND work_date = ? AND shift_code = ?";
        try (Cursor cursor = db.rawQuery(queryReg, new String[]{String.valueOf(staffId), workDate, shiftCode})) {
            if (cursor.moveToFirst()) {
                int existingId = cursor.getInt(0);
                ContentValues updateVal = new ContentValues();
                updateVal.put("note", note);
                updateVal.put("status", "CHO_DUYET");
                return db.update(TABLE_SHIFT_REGISTRATIONS, updateVal, "id = ?", new String[]{String.valueOf(existingId)}) > 0;
            }
        }

        String timeStamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        ContentValues values = new ContentValues();
        values.put("staff_id", staffId);
        values.put("work_date", workDate);
        values.put("shift_code", shiftCode);
        values.put("note", note);
        values.put("status", "CHO_DUYET");
        values.put("created_at", timeStamp);

        return db.insert(TABLE_SHIFT_REGISTRATIONS, null, values) != -1;
    }

    public boolean cancelShiftRegistration(int regId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_SHIFT_REGISTRATIONS, "id = ? AND status = 'CHO_DUYET'", new String[]{String.valueOf(regId)});
        return rows > 0;
    }

    public List<ShiftRegistration> getRegistrationsByStaff(int staffId) {
        List<ShiftRegistration> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT sr.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_REGISTRATIONS + " sr " +
                "LEFT JOIN " + TABLE_USERS + " u ON sr.staff_id = u.id " +
                "WHERE sr.staff_id = ? " +
                "ORDER BY sr.work_date DESC, sr.id DESC";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(staffId)})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftRegistration(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<ShiftRegistration> getRegistrationsByDate(String workDate) {
        List<ShiftRegistration> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT sr.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_REGISTRATIONS + " sr " +
                "LEFT JOIN " + TABLE_USERS + " u ON sr.staff_id = u.id " +
                "WHERE sr.work_date = ? " +
                "ORDER BY sr.shift_code ASC, sr.id ASC";
        try (Cursor cursor = db.rawQuery(query, new String[]{workDate})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftRegistration(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<ShiftRegistration> getPendingRegistrations() {
        List<ShiftRegistration> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT sr.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_REGISTRATIONS + " sr " +
                "LEFT JOIN " + TABLE_USERS + " u ON sr.staff_id = u.id " +
                "WHERE sr.status = 'CHO_DUYET' " +
                "ORDER BY sr.work_date ASC, sr.shift_code ASC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftRegistration(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getPendingRegistrationCount() {
        SQLiteDatabase db = getReadableDatabase();
        int count = 0;
        String query = "SELECT COUNT(*) FROM " + TABLE_SHIFT_REGISTRATIONS + " WHERE status = 'CHO_DUYET'";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        }
        return count;
    }

    public boolean approveRegistrationToSchedule(int regId, String positionNote) {
        SQLiteDatabase db = getWritableDatabase();
        ShiftRegistration reg = null;
        String query = "SELECT sr.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_REGISTRATIONS + " sr " +
                "LEFT JOIN " + TABLE_USERS + " u ON sr.staff_id = u.id " +
                "WHERE sr.id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(regId)})) {
            if (cursor.moveToFirst()) {
                reg = cursorToShiftRegistration(cursor);
            }
        }

        if (reg == null) return false;

        String result = assignStaffToRoleSlot(reg.getWorkDate(), reg.getShiftCode(), positionNote != null ? positionNote : "PHA_CHE", reg.getStaffId());
        return "OK".equals(result);
    }

    public boolean rejectShiftRegistration(int regId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", "TU_CHOI");
        int rows = db.update(TABLE_SHIFT_REGISTRATIONS, values, "id = ?", new String[]{String.valueOf(regId)});
        return rows > 0;
    }

    private ShiftRegistration cursorToShiftRegistration(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        int staffId = cursor.getInt(cursor.getColumnIndexOrThrow("staff_id"));
        String staffName = cursor.getString(cursor.getColumnIndexOrThrow("staff_name"));
        String workDate = cursor.getString(cursor.getColumnIndexOrThrow("work_date"));
        String shiftCode = cursor.getString(cursor.getColumnIndexOrThrow("shift_code"));
        String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));

        return new ShiftRegistration(id, staffId, staffName, workDate, shiftCode, note, status, createdAt);
    }

    // --- Work Schedules & Headcount ---

    public List<WorkSchedule> getSchedulesByDate(String workDate) {
        List<WorkSchedule> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT ws.*, u.full_name AS staff_name " +
                "FROM " + TABLE_WORK_SCHEDULES + " ws " +
                "LEFT JOIN " + TABLE_USERS + " u ON ws.staff_id = u.id " +
                "WHERE ws.work_date = ? " +
                "ORDER BY ws.shift_code ASC, ws.id ASC";
        try (Cursor cursor = db.rawQuery(query, new String[]{workDate})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToWorkSchedule(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<WorkSchedule> getSchedulesByDateAndShift(String workDate, String shiftCode) {
        List<WorkSchedule> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT ws.*, u.full_name AS staff_name " +
                "FROM " + TABLE_WORK_SCHEDULES + " ws " +
                "LEFT JOIN " + TABLE_USERS + " u ON ws.staff_id = u.id " +
                "WHERE ws.work_date = ? AND ws.shift_code = ? " +
                "ORDER BY ws.id ASC";
        try (Cursor cursor = db.rawQuery(query, new String[]{workDate, shiftCode})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToWorkSchedule(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<WorkSchedule> getSchedulesByStaff(int staffId) {
        List<WorkSchedule> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT ws.*, u.full_name AS staff_name " +
                "FROM " + TABLE_WORK_SCHEDULES + " ws " +
                "LEFT JOIN " + TABLE_USERS + " u ON ws.staff_id = u.id " +
                "WHERE ws.staff_id = ? " +
                "ORDER BY ws.work_date DESC, ws.shift_code ASC";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(staffId)})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToWorkSchedule(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getAssignedStaffCount(String workDate, String shiftCode) {
        SQLiteDatabase db = getReadableDatabase();
        int count = 0;
        String query = "SELECT COUNT(*) FROM " + TABLE_WORK_SCHEDULES + " WHERE work_date = ? AND shift_code = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{workDate, shiftCode})) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        }
        return count;
    }

    public boolean assignStaffToShiftManual(int staffId, String workDate, String shiftCode, String positionNote) {
        String res = assignStaffToRoleSlot(workDate, shiftCode, positionNote != null ? positionNote : "PHA_CHE", staffId);
        return "OK".equals(res);
    }

    public boolean removeSchedule(int scheduleId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_WORK_SCHEDULES, "id = ?", new String[]{String.valueOf(scheduleId)});
        return rows > 0;
    }

    private WorkSchedule cursorToWorkSchedule(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        int staffId = cursor.getInt(cursor.getColumnIndexOrThrow("staff_id"));
        String staffName = cursor.getString(cursor.getColumnIndexOrThrow("staff_name"));
        String workDate = cursor.getString(cursor.getColumnIndexOrThrow("work_date"));
        String shiftCode = cursor.getString(cursor.getColumnIndexOrThrow("shift_code"));
        String positionNote = cursor.getString(cursor.getColumnIndexOrThrow("position_note"));

        return new WorkSchedule(id, staffId, staffName, workDate, shiftCode, positionNote);
    }

    // --- Check-in / Check-out, Cash Handover & Payroll ---

    public ShiftLog getActiveShiftByStaff(int staffId) {
        SQLiteDatabase db = getReadableDatabase();
        ShiftLog log = null;
        String query = "SELECT sl.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_LOGS + " sl " +
                "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                "WHERE sl.staff_id = ? AND sl.status = 'DANG_TRUC'";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(staffId)})) {
            if (cursor.moveToFirst()) {
                log = cursorToShiftLog(cursor);
            }
        }
        return log;
    }

    public List<ShiftLog> getAllActiveShifts() {
        List<ShiftLog> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT sl.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_LOGS + " sl " +
                "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                "WHERE sl.status = 'DANG_TRUC' " +
                "ORDER BY sl.id DESC";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftLog(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int calculateCashSalesSince(String checkInDateTime) {
        if (checkInDateTime == null || checkInDateTime.isEmpty()) return 0;
        SQLiteDatabase db = getReadableDatabase();
        int cashTotal = 0;

        String checkInPrefix = checkInDateTime.length() >= 16 ? checkInDateTime.substring(0, 16) : checkInDateTime;
        String query = "SELECT SUM(final_amount) FROM " + TABLE_ORDERS +
                " WHERE status = 'HOAN_THANH' AND payment_method LIKE '%Tiền mặt%' " +
                " AND order_date >= ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{checkInPrefix})) {
            if (cursor.moveToFirst()) {
                cashTotal = cursor.getInt(0);
            }
        }
        return cashTotal;
    }

    public long checkInShift(int staffId, String shiftCode, String roleSlot, int openingCash, String note) {
        if (getActiveShiftByStaff(staffId) != null) {
            return -1; // Staff already active in a shift
        }

        SimpleDateFormat sdfFull = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date now = new Date();
        String timeStamp = sdfFull.format(now);
        String todayDate = sdfDate.format(now);

        int targetHour = 6, targetMin = 30;
        if ("CA_2".equalsIgnoreCase(shiftCode)) {
            targetHour = 12;
            targetMin = 0;
        } else if ("CA_3".equalsIgnoreCase(shiftCode)) {
            targetHour = 17;
            targetMin = 30;
        }

        Calendar targetCal = Calendar.getInstance();
        targetCal.setTime(now);
        targetCal.set(Calendar.HOUR_OF_DAY, targetHour);
        targetCal.set(Calendar.MINUTE, targetMin);
        targetCal.set(Calendar.SECOND, 0);
        targetCal.add(Calendar.MINUTE, 5); // 5 min grace period

        int lateMinutes = 0;
        String attendanceStatus = "DUNG_GIO";
        if (now.after(targetCal.getTime())) {
            long diffMs = now.getTime() - (targetCal.getTimeInMillis() - 5 * 60 * 1000);
            lateMinutes = (int) (diffMs / (1000 * 60));
            attendanceStatus = "DI_TRE";
        }

        boolean isPhaChe = "PHA_CHE".equalsIgnoreCase(roleSlot);
        int finalOpeningCash = isPhaChe ? 0 : openingCash;
        String prefix = isPhaChe ? "[PHA_CHE] " : "[GIU_CASH] ";
        String fullNote = prefix + (note != null ? note : "Bắt đầu ca trực");

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("staff_id", staffId);
        values.put("shift_code", shiftCode);
        values.put("work_date", todayDate);
        values.put("check_in_time", timeStamp);
        values.put("attendance_status", attendanceStatus);
        values.put("late_minutes", lateMinutes);
        values.put("opening_cash", finalOpeningCash);
        values.put("note", fullNote);
        values.put("status", "DANG_TRUC");

        return db.insert(TABLE_SHIFT_LOGS, null, values);
    }

    public long checkInShift(int staffId, String shiftCode, int openingCash, String note) {
        return checkInShift(staffId, shiftCode, "GIU_CASH", openingCash, note);
    }

    public ShiftLog checkOutShift(int shiftLogId, int closingCash, String handoverNote) {
        SQLiteDatabase db = getWritableDatabase();
        ShiftLog activeLog = null;
        String query = "SELECT sl.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_LOGS + " sl " +
                "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                "WHERE sl.id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(shiftLogId)})) {
            if (cursor.moveToFirst()) {
                activeLog = cursorToShiftLog(cursor);
            }
        }

        if (activeLog == null || !"DANG_TRUC".equalsIgnoreCase(activeLog.getStatus())) {
            return null;
        }

        SimpleDateFormat sdfFull = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Date now = new Date();
        String checkOutTimeStamp = sdfFull.format(now);

        double workHours = 5.0; // default
        try {
            Date inDate = sdfFull.parse(activeLog.getCheckInTime());
            if (inDate != null) {
                long diffMs = now.getTime() - inDate.getTime();
                workHours = Math.max(0.5, Math.round((diffMs / (1000.0 * 60.0 * 60.0)) * 100.0) / 100.0);
            }
        } catch (Exception ignored) {
        }

        boolean isPhaChe = activeLog.getNote() != null && activeLog.getNote().contains("[PHA_CHE]");

        int cashSales = isPhaChe ? 0 : calculateCashSalesSince(activeLog.getCheckInTime());
        int finalClosingCash = isPhaChe ? 0 : closingCash;
        int cashDifference = isPhaChe ? 0 : (finalClosingCash - (activeLog.getOpeningCash() + cashSales));

        User userObj = getUserById(activeLog.getStaffId());
        int hourlyRate = userObj != null ? userObj.getHourlyRate() : 17000;
        int wageEarned = (int) Math.round(workHours * hourlyRate);

        String fullNote = (activeLog.getNote() != null ? activeLog.getNote() : "") +
                (handoverNote != null && !handoverNote.trim().isEmpty() ? " | " + handoverNote : "");

        ContentValues values = new ContentValues();
        values.put("check_out_time", checkOutTimeStamp);
        values.put("work_hours", workHours);
        values.put("cash_sales", cashSales);
        values.put("closing_cash", finalClosingCash);
        values.put("cash_difference", cashDifference);
        values.put("wage_earned", wageEarned);
        values.put("note", fullNote);
        values.put("status", "DA_KET_CA");

        db.update(TABLE_SHIFT_LOGS, values, "id = ?", new String[]{String.valueOf(shiftLogId)});

        activeLog.setCheckOutTime(checkOutTimeStamp);
        activeLog.setWorkHours(workHours);
        activeLog.setCashSales(cashSales);
        activeLog.setClosingCash(finalClosingCash);
        activeLog.setCashDifference(cashDifference);
        activeLog.setWageEarned(wageEarned);
        activeLog.setNote(fullNote);
        activeLog.setStatus("DA_KET_CA");

        return activeLog;
    }

    public List<ShiftLog> getAllShiftLogs(String shiftFilter) {
        List<ShiftLog> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query;
        String[] args = null;

        if (shiftFilter == null || shiftFilter.isEmpty() || shiftFilter.equalsIgnoreCase("ALL") || shiftFilter.equalsIgnoreCase("Tất cả")) {
            query = "SELECT sl.*, u.full_name AS staff_name " +
                    "FROM " + TABLE_SHIFT_LOGS + " sl " +
                    "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                    "ORDER BY sl.id DESC";
        } else {
            query = "SELECT sl.*, u.full_name AS staff_name " +
                    "FROM " + TABLE_SHIFT_LOGS + " sl " +
                    "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                    "WHERE sl.shift_code = ? " +
                    "ORDER BY sl.id DESC";
            args = new String[]{shiftFilter};
        }

        try (Cursor cursor = db.rawQuery(query, args)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftLog(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<ShiftLog> getShiftLogsByStaff(int staffId) {
        List<ShiftLog> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT sl.*, u.full_name AS staff_name " +
                "FROM " + TABLE_SHIFT_LOGS + " sl " +
                "LEFT JOIN " + TABLE_USERS + " u ON sl.staff_id = u.id " +
                "WHERE sl.staff_id = ? " +
                "ORDER BY sl.id DESC";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(staffId)})) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToShiftLog(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<StaffPayroll> getStaffPayrollSummary() {
        List<StaffPayroll> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT u.id AS staff_id, u.full_name, u.username, u.staff_level, u.hourly_rate, " +
                "COUNT(sl.id) AS total_shifts, " +
                "SUM(sl.work_hours) AS total_hours, " +
                "SUM(CASE WHEN sl.attendance_status = 'DI_TRE' THEN 1 ELSE 0 END) AS late_count, " +
                "SUM(sl.wage_earned) AS total_wage " +
                "FROM " + TABLE_USERS + " u " +
                "LEFT JOIN " + TABLE_SHIFT_LOGS + " sl ON u.id = sl.staff_id AND sl.status = 'DA_KET_CA' " +
                "WHERE u.role = 'STAFF' " +
                "GROUP BY u.id, u.full_name, u.username, u.staff_level, u.hourly_rate " +
                "ORDER BY total_wage DESC";

        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int staffId = cursor.getInt(cursor.getColumnIndexOrThrow("staff_id"));
                    String fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name"));
                    String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
                    String staffLevel = cursor.getString(cursor.getColumnIndexOrThrow("staff_level"));
                    int hourlyRate = cursor.getInt(cursor.getColumnIndexOrThrow("hourly_rate"));
                    int totalShifts = cursor.getInt(cursor.getColumnIndexOrThrow("total_shifts"));
                    double totalHours = cursor.getDouble(cursor.getColumnIndexOrThrow("total_hours"));
                    int lateCount = cursor.getInt(cursor.getColumnIndexOrThrow("late_count"));
                    int totalWage = cursor.getInt(cursor.getColumnIndexOrThrow("total_wage"));

                    list.add(new StaffPayroll(staffId, fullName, username, staffLevel, hourlyRate, totalShifts, totalHours, lateCount, totalWage));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getTotalPayrollCost() {
        SQLiteDatabase db = getReadableDatabase();
        int total = 0;
        String query = "SELECT SUM(wage_earned) FROM " + TABLE_SHIFT_LOGS + " WHERE status = 'DA_KET_CA'";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
        }
        return total;
    }

    private ShiftLog cursorToShiftLog(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        int staffId = cursor.getInt(cursor.getColumnIndexOrThrow("staff_id"));
        String staffName = cursor.getString(cursor.getColumnIndexOrThrow("staff_name"));
        String shiftCode = cursor.getString(cursor.getColumnIndexOrThrow("shift_code"));
        String workDate = cursor.getString(cursor.getColumnIndexOrThrow("work_date"));
        String checkInTime = cursor.getString(cursor.getColumnIndexOrThrow("check_in_time"));
        String checkOutTime = cursor.getString(cursor.getColumnIndexOrThrow("check_out_time"));
        String attendanceStatus = cursor.getString(cursor.getColumnIndexOrThrow("attendance_status"));
        int lateMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("late_minutes"));
        double workHours = cursor.getDouble(cursor.getColumnIndexOrThrow("work_hours"));
        int openingCash = cursor.getInt(cursor.getColumnIndexOrThrow("opening_cash"));
        int cashSales = cursor.getInt(cursor.getColumnIndexOrThrow("cash_sales"));
        int closingCash = cursor.getInt(cursor.getColumnIndexOrThrow("closing_cash"));
        int cashDifference = cursor.getInt(cursor.getColumnIndexOrThrow("cash_difference"));
        int wageEarned = cursor.getInt(cursor.getColumnIndexOrThrow("wage_earned"));
        String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));
        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

        return new ShiftLog(id, staffId, staffName, shiftCode, workDate, checkInTime, checkOutTime, attendanceStatus, lateMinutes, workHours, openingCash, cashSales, closingCash, cashDifference, wageEarned, note, status);
    }
}
