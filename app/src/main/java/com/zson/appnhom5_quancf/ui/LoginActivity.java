package com.zson.appnhom5_quancf.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zson.appnhom5_quancf.MainActivity;
import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText edtUsername, edtPassword;
    private Button btnLogin, btnGoRegister, btnDemoKhach, btnDemoStaff, btnDemoAdmin;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        btnDemoKhach = findViewById(R.id.btnDemoKhach);
        btnDemoStaff = findViewById(R.id.btnDemoStaff);
        btnDemoAdmin = findViewById(R.id.btnDemoAdmin);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());

        btnGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnDemoKhach.setOnClickListener(v -> {
            edtUsername.setText("khach");
            edtPassword.setText("123");
        });

        btnDemoStaff.setOnClickListener(v -> {
            edtUsername.setText("nv1");
            edtPassword.setText("123");
        });

        btnDemoAdmin.setOnClickListener(v -> {
            edtUsername.setText("admin");
            edtPassword.setText("123");
        });
    }

    private void handleLogin() {
        String username = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (username.isEmpty()) {
            edtUsername.setError("Vui lòng nhập tên đăng nhập");
            edtUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return;
        }

        User user = dbHelper.login(username, password);
        if (user != null) {
            if (!user.isActive()) {
                Toast.makeText(this, "Tài khoản của bạn đã bị khóa bởi Quản trị viên!", Toast.LENGTH_LONG).show();
                return;
            }

            sessionManager.saveSession(user);
            Toast.makeText(this, "Đăng nhập thành công với vai trò: " + user.getRole(), Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Tài khoản hoặc mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
        }
    }
}
