package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.adapter.ShiftLogAdapter;
import com.zson.appnhom5_quancf.adapter.StaffPayrollAdapter;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.ShiftLog;
import com.zson.appnhom5_quancf.model.ShiftRegistration;
import com.zson.appnhom5_quancf.model.StaffPayroll;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.model.WorkSchedule;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminShiftActivity extends AppCompatActivity {

    private Button btnBackAdminShift, btnAdminTabSchedule, btnAdminTabPayroll, btnAdminWeekThis, btnAdminWeekNext;
    private Button btnCa1CashSlot, btnCa1BrewSlot, btnCa2CashSlot, btnCa2BrewSlot, btnCa3CashSlot, btnCa3BrewSlot;

    private TextView tvAdminActiveShiftsInfo, tvAdminSelectedDateLabel;
    private TextView tvCa1Badge, tvCa2Badge, tvCa3Badge, tvAdminTotalPayrollCost;

    private LinearLayout containerAdminTabSchedule, containerAdminTabPayroll, containerDayOfWeekButtons;
    private RecyclerView rvStaffPayroll, rvAllShiftLogs;

    private StaffPayrollAdapter payrollAdapter;
    private ShiftLogAdapter shiftLogAdapter;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private boolean isNextWeek = false;
    private int selectedDayIndex = 0; // 0..6 (Mon..Sun)
    private final List<String> currentWeekDates = new ArrayList<>();
    private final String[] dayShortNames = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
    private Button[] dayButtons = new Button[7];

    private final SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat sdfDayMonth = new SimpleDateFormat("dd/MM", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Chỉ Admin mới có quyền điều phối xếp ca & quản lý bảng lương!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_shift);
        dbHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerViews();
        setupListeners();
        refreshAllData();
    }

    private void initViews() {
        btnBackAdminShift = findViewById(R.id.btnBackAdminShift);
        btnAdminTabSchedule = findViewById(R.id.btnAdminTabSchedule);
        btnAdminTabPayroll = findViewById(R.id.btnAdminTabPayroll);

        btnAdminWeekThis = findViewById(R.id.btnAdminWeekThis);
        btnAdminWeekNext = findViewById(R.id.btnAdminWeekNext);

        btnCa1CashSlot = findViewById(R.id.btnCa1CashSlot);
        btnCa1BrewSlot = findViewById(R.id.btnCa1BrewSlot);
        btnCa2CashSlot = findViewById(R.id.btnCa2CashSlot);
        btnCa2BrewSlot = findViewById(R.id.btnCa2BrewSlot);
        btnCa3CashSlot = findViewById(R.id.btnCa3CashSlot);
        btnCa3BrewSlot = findViewById(R.id.btnCa3BrewSlot);

        tvAdminActiveShiftsInfo = findViewById(R.id.tvAdminActiveShiftsInfo);
        tvAdminSelectedDateLabel = findViewById(R.id.tvAdminSelectedDateLabel);

        tvCa1Badge = findViewById(R.id.tvCa1Badge);
        tvCa2Badge = findViewById(R.id.tvCa2Badge);
        tvCa3Badge = findViewById(R.id.tvCa3Badge);
        tvAdminTotalPayrollCost = findViewById(R.id.tvAdminTotalPayrollCost);

        containerAdminTabSchedule = findViewById(R.id.containerAdminTabSchedule);
        containerAdminTabPayroll = findViewById(R.id.containerAdminTabPayroll);
        containerDayOfWeekButtons = findViewById(R.id.containerDayOfWeekButtons);

        rvStaffPayroll = findViewById(R.id.rvStaffPayroll);
        rvAllShiftLogs = findViewById(R.id.rvAllShiftLogs);
    }

    private void setupRecyclerViews() {
        rvStaffPayroll.setLayoutManager(new LinearLayoutManager(this));
        payrollAdapter = new StaffPayrollAdapter(this, new ArrayList<>(), payroll -> showEditSalaryTierDialog(payroll));
        rvStaffPayroll.setAdapter(payrollAdapter);

        rvAllShiftLogs.setLayoutManager(new LinearLayoutManager(this));
        shiftLogAdapter = new ShiftLogAdapter(this, new ArrayList<>());
        rvAllShiftLogs.setAdapter(shiftLogAdapter);
    }

    private void setupListeners() {
        btnBackAdminShift.setOnClickListener(v -> finish());

        btnAdminTabSchedule.setOnClickListener(v -> showAdminTab(1));
        btnAdminTabPayroll.setOnClickListener(v -> showAdminTab(2));

        btnAdminWeekThis.setOnClickListener(v -> {
            isNextWeek = false;
            updateWeekToggleButtons();
            refreshScheduleTab();
        });

        btnAdminWeekNext.setOnClickListener(v -> {
            isNextWeek = true;
            updateWeekToggleButtons();
            refreshScheduleTab();
        });

        // Slot buttons click
        btnCa1CashSlot.setOnClickListener(v -> showAssignSlotDialog("CA_1", "GIU_CASH"));
        btnCa1BrewSlot.setOnClickListener(v -> showAssignSlotDialog("CA_1", "PHA_CHE"));

        btnCa2CashSlot.setOnClickListener(v -> showAssignSlotDialog("CA_2", "GIU_CASH"));
        btnCa2BrewSlot.setOnClickListener(v -> showAssignSlotDialog("CA_2", "PHA_CHE"));

        btnCa3CashSlot.setOnClickListener(v -> showAssignSlotDialog("CA_3", "GIU_CASH"));
        btnCa3BrewSlot.setOnClickListener(v -> showAssignSlotDialog("CA_3", "PHA_CHE"));
    }

    private void updateWeekToggleButtons() {
        btnAdminWeekThis.setBackgroundResource(!isNextWeek ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnAdminWeekThis.setTextColor(ContextCompat.getColor(this, !isNextWeek ? R.color.bg_white : R.color.accent_green));

        btnAdminWeekNext.setBackgroundResource(isNextWeek ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnAdminWeekNext.setTextColor(ContextCompat.getColor(this, isNextWeek ? R.color.bg_white : R.color.accent_green));
    }

    private void showAdminTab(int tabIndex) {
        btnAdminTabSchedule.setBackgroundResource(tabIndex == 1 ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnAdminTabSchedule.setTextColor(ContextCompat.getColor(this, tabIndex == 1 ? R.color.bg_white : R.color.accent_green));

        btnAdminTabPayroll.setBackgroundResource(tabIndex == 2 ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnAdminTabPayroll.setTextColor(ContextCompat.getColor(this, tabIndex == 2 ? R.color.bg_white : R.color.accent_green));

        containerAdminTabSchedule.setVisibility(tabIndex == 1 ? View.VISIBLE : View.GONE);
        containerAdminTabPayroll.setVisibility(tabIndex == 2 ? View.VISIBLE : View.GONE);
    }

    private void refreshAllData() {
        refreshHeroHeader();
        refreshScheduleTab();
        refreshPayrollTab();
    }

    private void refreshHeroHeader() {
        List<ShiftLog> activeShifts = dbHelper.getAllActiveShifts();
        if (activeShifts == null || activeShifts.isEmpty()) {
            tvAdminActiveShiftsInfo.setText("🟢 Đang trực tại quầy: Chưa có nhân viên vào ca");
        } else {
            StringBuilder sb = new StringBuilder("🟢 Đang trực tại quầy: ");
            for (int i = 0; i < activeShifts.size(); i++) {
                ShiftLog log = activeShifts.get(i);
                sb.append(log.getStaffName()).append(" (").append(log.getShiftCode()).append(")");
                if (i < activeShifts.size() - 1) sb.append(", ");
            }
            tvAdminActiveShiftsInfo.setText(sb.toString());
        }
    }

    private void calculateWeekDates() {
        currentWeekDates.clear();
        Calendar cal = Calendar.getInstance();

        if (isNextWeek) {
            cal.add(Calendar.WEEK_OF_YEAR, 1);
        }

        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int diffToMonday = Calendar.MONDAY - dayOfWeek;
        if (dayOfWeek == Calendar.SUNDAY) {
            diffToMonday = -6;
        }
        cal.add(Calendar.DAY_OF_MONTH, diffToMonday);

        for (int i = 0; i < 7; i++) {
            currentWeekDates.add(sdfDate.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void refreshScheduleTab() {
        calculateWeekDates();
        renderDayOfWeekButtons();

        if (selectedDayIndex < 0 || selectedDayIndex >= currentWeekDates.size()) {
            selectedDayIndex = 0;
        }

        String selectedDate = currentWeekDates.get(selectedDayIndex);
        tvAdminSelectedDateLabel.setText(selectedDate);

        // Render Shift Cards for Selected Day
        renderShiftSlot("CA_1", selectedDate, tvCa1Badge, btnCa1CashSlot, btnCa1BrewSlot);
        renderShiftSlot("CA_2", selectedDate, tvCa2Badge, btnCa2CashSlot, btnCa2BrewSlot);
        renderShiftSlot("CA_3", selectedDate, tvCa3Badge, btnCa3CashSlot, btnCa3BrewSlot);
    }

    private void renderDayOfWeekButtons() {
        containerDayOfWeekButtons.removeAllViews();

        for (int i = 0; i < 7; i++) {
            final int index = i;
            String dateStr = currentWeekDates.get(i);

            Button btnDay = new AppCompatButton(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 110, 1.0f);
            lp.setMargins(2, 0, 2, 0);
            btnDay.setLayoutParams(lp);
            btnDay.setPadding(0, 0, 0, 0);
            btnDay.setTextSize(11);

            // Check if all 6 slots for the day are filled
            int countFilled = 0;
            String[] codes = {"CA_1", "CA_2", "CA_3"};
            for (String code : codes) {
                if (dbHelper.getScheduleSlot(dateStr, code, "GIU_CASH") != null) countFilled++;
                if (dbHelper.getScheduleSlot(dateStr, code, "PHA_CHE") != null) countFilled++;
            }

            String label = dayShortNames[i] + (countFilled >= 6 ? "✓" : "");
            btnDay.setText(label);

            if (i == selectedDayIndex) {
                btnDay.setBackgroundResource(R.drawable.bg_btn_primary);
                btnDay.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
            } else {
                btnDay.setBackgroundResource(R.drawable.bg_btn_outline);
                btnDay.setTextColor(ContextCompat.getColor(this, countFilled >= 6 ? R.color.accent_green : R.color.text_primary));
            }

            btnDay.setOnClickListener(v -> {
                selectedDayIndex = index;
                refreshScheduleTab();
            });

            dayButtons[i] = btnDay;
            containerDayOfWeekButtons.addView(btnDay);
        }
    }

    private void renderShiftSlot(String shiftCode, String workDate, TextView tvBadge, Button btnCash, Button btnBrew) {
        WorkSchedule cashSched = dbHelper.getScheduleSlot(workDate, shiftCode, "GIU_CASH");
        WorkSchedule brewSched = dbHelper.getScheduleSlot(workDate, shiftCode, "PHA_CHE");

        int count = 0;
        if (cashSched != null) count++;
        if (brewSched != null) count++;

        if (count == 2) {
            tvBadge.setText("✔ Đủ 2/2 NV");
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
        } else {
            tvBadge.setText("⚠️ Thiếu (" + count + "/2)");
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.danger_red));
        }

        if (cashSched != null) {
            btnCash.setText("💵 " + cashSched.getStaffName());
            btnCash.setBackgroundResource(R.drawable.bg_btn_primary);
            btnCash.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
        } else {
            btnCash.setText("+ Xếp Thu ngân Giữ Cash");
            btnCash.setBackgroundResource(R.drawable.bg_btn_outline);
            btnCash.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
        }

        if (brewSched != null) {
            btnBrew.setText("☕ " + brewSched.getStaffName());
            btnBrew.setBackgroundResource(R.drawable.bg_btn_primary);
            btnBrew.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
        } else {
            btnBrew.setText("+ Xếp Nhân viên Pha chế");
            btnBrew.setBackgroundResource(R.drawable.bg_btn_outline);
            btnBrew.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
        }
    }

    private void showAssignSlotDialog(String shiftCode, String roleSlot) {
        String workDate = currentWeekDates.get(selectedDayIndex);
        String roleLabel = "GIU_CASH".equalsIgnoreCase(roleSlot) ? "Thu ngân Giữ Cash" : "Nhân viên Pha chế";

        List<User> staffList = dbHelper.getUsersByRole("STAFF");
        if (staffList == null || staffList.isEmpty()) {
            Toast.makeText(this, "Hệ thống chưa có nhân viên nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Separate staff who registered "Rảnh" for this slot vs others
        List<ShiftRegistration> dateRegs = dbHelper.getRegistrationsByDate(workDate);
        List<Integer> registeredStaffIds = new ArrayList<>();
        if (dateRegs != null) {
            for (ShiftRegistration reg : dateRegs) {
                if (shiftCode.equalsIgnoreCase(reg.getShiftCode()) && "CHO_DUYET".equalsIgnoreCase(reg.getStatus())) {
                    registeredStaffIds.add(reg.getStaffId());
                }
            }
        }

        List<User> sortedStaff = new ArrayList<>();
        // Registered staff first
        for (User u : staffList) {
            if (registeredStaffIds.contains(u.getId())) {
                sortedStaff.add(u);
            }
        }
        // Then other staff
        for (User u : staffList) {
            if (!registeredStaffIds.contains(u.getId())) {
                sortedStaff.add(u);
            }
        }

        List<String> options = new ArrayList<>();
        for (User u : sortedStaff) {
            boolean isReg = registeredStaffIds.contains(u.getId());
            String levelLabel = User.getStaffLevelLabel(u.getStaffLevel());
            String prefix = isReg ? "✋ [Báo rảnh] " : "   ";
            options.add(prefix + u.getFullName() + " (" + levelLabel + ")");
        }
        options.add("🗑️ Bỏ trống vị trí này");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xếp vị trí " + roleLabel);

        builder.setItems(options.toArray(new String[0]), (dialog, which) -> {
            if (which == options.size() - 1) {
                // Clear slot
                dbHelper.clearRoleSlot(workDate, shiftCode, roleSlot);
                Toast.makeText(this, "Đã bỏ trống vị trí!", Toast.LENGTH_SHORT).show();
                refreshScheduleTab();
            } else {
                User selectedUser = sortedStaff.get(which);
                String result = dbHelper.assignStaffToRoleSlot(workDate, shiftCode, roleSlot, selectedUser.getId());
                if ("OK".equals(result)) {
                    Toast.makeText(this, "Đã xếp " + selectedUser.getFullName() + " vào vị trí " + roleLabel + "!", Toast.LENGTH_SHORT).show();
                    refreshScheduleTab();
                } else {
                    Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void refreshPayrollTab() {
        List<StaffPayroll> payrolls = dbHelper.getStaffPayrollSummary();
        int totalCost = dbHelper.getTotalPayrollCost();

        tvAdminTotalPayrollCost.setText(FormatUtils.formatCurrency(totalCost));

        if (payrolls != null) {
            payrollAdapter.updateList(payrolls);
        }

        List<ShiftLog> allLogs = dbHelper.getAllShiftLogs("ALL");
        if (allLogs != null) {
            shiftLogAdapter.updateList(allLogs);
        }
    }

    private void showEditSalaryTierDialog(StaffPayroll payroll) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xét Bậc Lương - " + payroll.getFullName());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        TextView tvHint = new TextView(this);
        tvHint.setText("Chọn bậc lương quy định cho nhân viên:");
        tvHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        layout.addView(tvHint);

        RadioGroup rgTiers = new RadioGroup(this);
        rgTiers.setOrientation(RadioGroup.VERTICAL);
        rgTiers.setPadding(0, 10, 0, 10);

        RadioButton rbThuViec = new RadioButton(this);
        rbThuViec.setText("🌱 Thử việc (17.000đ / giờ)");
        rbThuViec.setTag("THU_VIEC");

        RadioButton rbChinhThuc = new RadioButton(this);
        rbChinhThuc.setText("⭐ Chính thức (21.000đ / giờ)");
        rbChinhThuc.setTag("CHINH_THUC");

        RadioButton rbLauNam = new RadioButton(this);
        rbLauNam.setText("👑 Lâu năm (25.000đ / giờ)");
        rbLauNam.setTag("LAU_NAM");

        rgTiers.addView(rbThuViec);
        rgTiers.addView(rbChinhThuc);
        rgTiers.addView(rbLauNam);
        layout.addView(rgTiers);

        TextView tvRateHint = new TextView(this);
        tvRateHint.setText("Mức lương/giờ tùy chỉnh (VNĐ):");
        tvRateHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        layout.addView(tvRateHint);

        EditText edtRate = new EditText(this);
        edtRate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        edtRate.setText(String.valueOf(payroll.getHourlyRate()));
        edtRate.setBackgroundResource(R.drawable.bg_input);
        edtRate.setPadding(20, 20, 20, 20);
        layout.addView(edtRate);

        // Pre-check current level
        String currentLevel = payroll.getStaffLevel() != null ? payroll.getStaffLevel() : "THU_VIEC";
        if ("LAU_NAM".equalsIgnoreCase(currentLevel)) {
            rbLauNam.setChecked(true);
        } else if ("CHINH_THUC".equalsIgnoreCase(currentLevel)) {
            rbChinhThuc.setChecked(true);
        } else {
            rbThuViec.setChecked(true);
        }

        rgTiers.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == rbThuViec.getId()) {
                edtRate.setText("17000");
            } else if (checkedId == rbChinhThuc.getId()) {
                edtRate.setText("21000");
            } else if (checkedId == rbLauNam.getId()) {
                edtRate.setText("25000");
            }
        });

        builder.setView(layout);

        builder.setPositiveButton("Lưu bậc lương", (dialog, which) -> {
            String selectedTier = "THU_VIEC";
            if (rbLauNam.isChecked()) selectedTier = "LAU_NAM";
            else if (rbChinhThuc.isChecked()) selectedTier = "CHINH_THUC";

            String rateStr = edtRate.getText().toString().trim();
            int newRate = rateStr.isEmpty() ? 17000 : Integer.parseInt(rateStr);

            boolean success = dbHelper.updateStaffSalaryTier(payroll.getStaffId(), selectedTier, newRate);
            if (success) {
                Toast.makeText(this, "Cập nhật bậc lương thành công!", Toast.LENGTH_SHORT).show();
                refreshPayrollTab();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
