package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.UserAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AdminUserActivity extends AppCompatActivity {

    private Button btnBackAdminUser, btnAddStaff;
    private Button btnUserFilterAll, btnUserFilterStaff, btnUserFilterUser, btnUserFilterAdmin;
    private Button[] filterButtons;
    private RecyclerView rvUsers;

    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private String selectedRoleFilter = "ALL";
    private final String[] roles = {"STAFF", "USER"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Quyền truy cập bị từ chối! Chỉ Admin mới được vào.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_user);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadUsers();
    }

    private void initViews() {
        btnBackAdminUser = findViewById(R.id.btnBackAdminUser);
        btnAddStaff = findViewById(R.id.btnAddStaff);

        btnUserFilterAll = findViewById(R.id.btnUserFilterAll);
        btnUserFilterStaff = findViewById(R.id.btnUserFilterStaff);
        btnUserFilterUser = findViewById(R.id.btnUserFilterUser);
        btnUserFilterAdmin = findViewById(R.id.btnUserFilterAdmin);
        filterButtons = new Button[]{btnUserFilterAll, btnUserFilterStaff, btnUserFilterUser, btnUserFilterAdmin};

        rvUsers = findViewById(R.id.rvUsers);
    }

    private void setupRecyclerView() {
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(this, userList, this::showUserManageDialog);
        rvUsers.setAdapter(userAdapter);
    }

    private void setupListeners() {
        btnBackAdminUser.setOnClickListener(v -> finish());

        btnUserFilterAll.setOnClickListener(v -> selectFilter("ALL", btnUserFilterAll));
        btnUserFilterStaff.setOnClickListener(v -> selectFilter("STAFF", btnUserFilterStaff));
        btnUserFilterUser.setOnClickListener(v -> selectFilter("USER", btnUserFilterUser));
        btnUserFilterAdmin.setOnClickListener(v -> selectFilter("ADMIN", btnUserFilterAdmin));

        btnAddStaff.setOnClickListener(v -> showAddStaffDialog());
    }

    private void selectFilter(String role, Button selectedBtn) {
        selectedRoleFilter = role;
        for (Button btn : filterButtons) {
            if (btn == selectedBtn) {
                btn.setBackgroundResource(R.drawable.bg_btn_primary);
                btn.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btn.setBackgroundResource(R.drawable.bg_btn_outline);
                btn.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            }
        }
        loadUsers();
    }

    private void loadUsers() {
        userList = dbHelper.getUsersByRole(selectedRoleFilter);
        if (userAdapter != null) {
            userAdapter.updateList(userList);
        }
    }

    private void showAddStaffDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_staff, null);

        EditText edtAddFullName = dialogView.findViewById(R.id.edtAddFullName);
        EditText edtAddUsername = dialogView.findViewById(R.id.edtAddUsername);
        EditText edtAddPassword = dialogView.findViewById(R.id.edtAddPassword);
        Spinner spAddRole = dialogView.findViewById(R.id.spAddRole);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAddRole.setAdapter(spinnerAdapter);

        builder.setView(dialogView);
        builder.setPositiveButton("Tạo tài khoản", (dialog, which) -> {
            String fullName = edtAddFullName.getText().toString().trim();
            String username = edtAddUsername.getText().toString().trim();
            String password = edtAddPassword.getText().toString().trim();
            String role = spAddRole.getSelectedItem() != null ? spAddRole.getSelectedItem().toString() : "STAFF";

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.checkUsernameExists(username)) {
                Toast.makeText(this, "Tên đăng nhập đã tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            User newUser = new User(username, password, fullName, role);
            boolean success = dbHelper.insertStaffOrUser(newUser);
            if (success) {
                Toast.makeText(this, "Tạo tài khoản [" + role + "] thành công!", Toast.LENGTH_SHORT).show();
                loadUsers();
            } else {
                Toast.makeText(this, "Thêm tài khoản thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showUserManageDialog(User targetUser) {
        if (targetUser.getId() == sessionManager.getUserId()) {
            Toast.makeText(this, "Đây là tài khoản Admin bạn đang đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] options = new String[]{
                targetUser.isActive() ? "🔒 Khóa tài khoản" : "🔓 Mở khóa tài khoản",
                "🔄 Đổi vai trò (Hiện tại: " + targetUser.getRole() + ")",
                "🔑 Đặt lại mật khẩu mặc định (123)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Quản lý tài khoản @" + targetUser.getUsername());
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                boolean newActiveState = !targetUser.isActive();
                dbHelper.updateUserActiveStatus(targetUser.getId(), newActiveState);
                String msg = newActiveState ? "Đã mở khóa tài khoản!" : "Đã khóa tài khoản!";
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                loadUsers();
            } else if (which == 1) {
                String newRole = "STAFF".equalsIgnoreCase(targetUser.getRole()) ? "USER" : "STAFF";
                dbHelper.updateUserRole(targetUser.getId(), newRole);
                Toast.makeText(this, "Đã đổi vai trò sang [" + newRole + "]", Toast.LENGTH_SHORT).show();
                loadUsers();
            } else if (which == 2) {
                dbHelper.resetUserPassword(targetUser.getId(), "123");
                Toast.makeText(this, "Đã đặt lại mật khẩu thành [123]!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Đóng", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
