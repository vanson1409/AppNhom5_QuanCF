package com.zson.appnhom5_quancf.ui;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.zson.appnhom5_quancf.R;
import com.zson.appnhom5_quancf.database.DatabaseHelper;
import com.zson.appnhom5_quancf.model.ShiftLog;
import com.zson.appnhom5_quancf.model.ShiftRegistration;
import com.zson.appnhom5_quancf.model.User;
import com.zson.appnhom5_quancf.model.WorkSchedule;
import com.zson.appnhom5_quancf.utils.FormatUtils;
import com.zson.appnhom5_quancf.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class StaffShiftActivity extends AppCompatActivity {

    private Button btnBackStaffShift, btnCheckInShift, btnCheckOutShift, btnWeekThis, btnWeekNext, btnSaveWeeklyReg;
    private TextView tvStaffShiftStatus, tvStaffShiftDetails, tvStaffLevelInfo;
    private TextView tvMyTotalShifts, tvMyTotalHours, tvMyTotalWage;
    private LinearLayout layoutCheckInForm, containerWeekGridRows;
    private Spinner spCheckInShiftCode, spCheckInRoleSlot;
    private EditText edtWeeklyNote;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ShiftLog currentActiveShift;
    private User currentUser;

    private boolean isNextWeek = false;
    private final List<String> currentWeekDates = new ArrayList<>(); // 7 dates Monday -> Sunday
    private final Set<String> localSelectedKeys = new HashSet<>(); // Keys: yyyy-MM-dd_CA_1

    private final String[] shiftCodes = {"CA_1", "CA_2", "CA_3"};
    private final String[] shiftCodeLabels = {
            "Ca 1 - Sáng (06:30 - 12:00)",
            "Ca 2 - Chiều (12:00 - 17:30)",
            "Ca 3 - Tối (17:30 - 22:30)"
    };
    private final String[] roleSlots = {"PHA_CHE", "GIU_CASH"};
    private final String[] roleSlotLabels = {"☕ Pha chế", "💵 Giữ Cash"};
    private final String[] dayOfWeekNames = {"Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật"};

    private final SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat sdfDayMonth = new SimpleDateFormat("dd/MM", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isStaffOrAdmin()) {
            Toast.makeText(this, "Chỉ Nhân viên hoặc Admin mới có quyền truy cập!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_staff_shift);
        dbHelper = new DatabaseHelper(this);
        currentUser = dbHelper.getUserById(sessionManager.getUserId());

        initViews();
        setupListeners();
        refreshShiftData();
    }

    private void initViews() {
        btnBackStaffShift = findViewById(R.id.btnBackStaffShift);
        btnCheckInShift = findViewById(R.id.btnCheckInShift);
        btnCheckOutShift = findViewById(R.id.btnCheckOutShift);
        btnWeekThis = findViewById(R.id.btnWeekThis);
        btnWeekNext = findViewById(R.id.btnWeekNext);
        btnSaveWeeklyReg = findViewById(R.id.btnSaveWeeklyReg);

        tvStaffShiftStatus = findViewById(R.id.tvStaffShiftStatus);
        tvStaffShiftDetails = findViewById(R.id.tvStaffShiftDetails);
        tvStaffLevelInfo = findViewById(R.id.tvStaffLevelInfo);

        tvMyTotalShifts = findViewById(R.id.tvMyTotalShifts);
        tvMyTotalHours = findViewById(R.id.tvMyTotalHours);
        tvMyTotalWage = findViewById(R.id.tvMyTotalWage);

        layoutCheckInForm = findViewById(R.id.layoutCheckInForm);
        containerWeekGridRows = findViewById(R.id.containerWeekGridRows);

        spCheckInShiftCode = findViewById(R.id.spCheckInShiftCode);
        spCheckInRoleSlot = findViewById(R.id.spCheckInRoleSlot);
        edtWeeklyNote = findViewById(R.id.edtWeeklyNote);

        ArrayAdapter<String> shiftAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, shiftCodeLabels);
        shiftAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCheckInShiftCode.setAdapter(shiftAdapter);

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roleSlotLabels);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCheckInRoleSlot.setAdapter(roleAdapter);
    }

    private void setupListeners() {
        btnBackStaffShift.setOnClickListener(v -> finish());

        btnWeekThis.setOnClickListener(v -> {
            isNextWeek = false;
            updateWeekToggleButtons();
            loadWeeklyGridData();
        });

        btnWeekNext.setOnClickListener(v -> {
            isNextWeek = true;
            updateWeekToggleButtons();
            loadWeeklyGridData();
        });

        btnCheckInShift.setOnClickListener(v -> handleCheckIn());
        btnCheckOutShift.setOnClickListener(v -> handleCheckOut());

        btnSaveWeeklyReg.setOnClickListener(v -> handleSaveWeeklyRegistrations());
    }

    private void updateWeekToggleButtons() {
        btnWeekThis.setBackgroundResource(!isNextWeek ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnWeekThis.setTextColor(ContextCompat.getColor(this, !isNextWeek ? R.color.bg_white : R.color.accent_green));

        btnWeekNext.setBackgroundResource(isNextWeek ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
        btnWeekNext.setTextColor(ContextCompat.getColor(this, isNextWeek ? R.color.bg_white : R.color.accent_green));
    }

    private void refreshShiftData() {
        int staffId = sessionManager.getUserId();
        currentUser = dbHelper.getUserById(staffId);
        currentActiveShift = dbHelper.getActiveShiftByStaff(staffId);

        if (currentActiveShift != null) {
            tvStaffShiftStatus.setText("🟢 ĐANG TRONG CA: " + WorkSchedule.getShiftLabel(currentActiveShift.getShiftCode()));
            tvStaffShiftStatus.setTextColor(ContextCompat.getColor(this, R.color.accent_green));

            boolean isPhaChe = currentActiveShift.getNote() != null && currentActiveShift.getNote().contains("[PHA_CHE]");
            String roleText = isPhaChe ? "☕ Pha chế" : "💵 Giữ Cash";

            String attText = "DI_TRE".equalsIgnoreCase(currentActiveShift.getAttendanceStatus())
                    ? "⚠️ Đi trễ " + currentActiveShift.getLateMinutes() + "p"
                    : "✔ Đúng giờ";

            tvStaffShiftDetails.setText("Vị trí: " + roleText + " • Vào ca: " + currentActiveShift.getCheckInTime() + " (" + attText + ")");
            tvStaffShiftDetails.setVisibility(View.VISIBLE);

            layoutCheckInForm.setVisibility(View.GONE);
            btnCheckOutShift.setVisibility(View.VISIBLE);
        } else {
            tvStaffShiftStatus.setText("⚪ Trạng thái: Chưa vào ca trực hôm nay");
            tvStaffShiftStatus.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

            tvStaffShiftDetails.setVisibility(View.GONE);

            layoutCheckInForm.setVisibility(View.VISIBLE);
            btnCheckOutShift.setVisibility(View.GONE);

            // Pre-select role if scheduled today
            String todayStr = sdfDate.format(new Date());
            for (String code : shiftCodes) {
                String schedRole = dbHelper.getStaffScheduledRole(staffId, todayStr, code);
                if (schedRole != null) {
                    for (int i = 0; i < shiftCodes.length; i++) {
                        if (shiftCodes[i].equalsIgnoreCase(code)) {
                            spCheckInShiftCode.setSelection(i);
                            break;
                        }
                    }
                    if ("PHA_CHE".equalsIgnoreCase(schedRole)) {
                        spCheckInRoleSlot.setSelection(0);
                    } else if ("GIU_CASH".equalsIgnoreCase(schedRole)) {
                        spCheckInRoleSlot.setSelection(1);
                    }
                    break;
                }
            }
        }

        // Staff Salary Tier Info
        if (currentUser != null) {
            String levelLabel = User.getStaffLevelLabel(currentUser.getStaffLevel());
            tvStaffLevelInfo.setText("Cấp bậc hiện tại: " + levelLabel + " (" + FormatUtils.formatCurrency(currentUser.getHourlyRate()) + "/giờ)");
        }

        // Stats Summary
        List<ShiftLog> myLogs = dbHelper.getShiftLogsByStaff(staffId);
        int completedShifts = 0;
        double totalHours = 0;
        int totalWage = 0;

        if (myLogs != null) {
            for (ShiftLog log : myLogs) {
                if ("DA_KET_CA".equalsIgnoreCase(log.getStatus())) {
                    completedShifts++;
                    totalHours += log.getWorkHours();
                    totalWage += log.getWageEarned();
                }
            }
        }

        tvMyTotalShifts.setText(completedShifts + " ca");
        tvMyTotalHours.setText(String.format(Locale.getDefault(), "%.1fh", totalHours));
        tvMyTotalWage.setText(FormatUtils.formatCurrency(totalWage));

        loadWeeklyGridData();
    }

    private void loadWeeklyGridData() {
        int staffId = sessionManager.getUserId();
        calculateWeekDates();

        localSelectedKeys.clear();

        // Query existing registrations for this staff
        List<ShiftRegistration> myRegs = dbHelper.getRegistrationsByStaff(staffId);
        if (myRegs != null) {
            for (ShiftRegistration reg : myRegs) {
                String key = reg.getWorkDate() + "_" + reg.getShiftCode();
                if ("CHO_DUYET".equalsIgnoreCase(reg.getStatus()) && currentWeekDates.contains(reg.getWorkDate())) {
                    localSelectedKeys.add(key);
                }
            }
        }

        containerWeekGridRows.removeAllViews();

        for (int i = 0; i < 7; i++) {
            String workDate = currentWeekDates.get(i);

            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER_VERTICAL);
            rowLayout.setPadding(0, 6, 0, 6);

            // Left label: Day Name & Date
            TextView tvDayLabel = new TextView(this);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(160, LinearLayout.LayoutParams.WRAP_CONTENT);
            tvDayLabel.setLayoutParams(labelLp);

            Calendar cal = Calendar.getInstance();
            try {
                Date d = sdfDate.parse(workDate);
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) {
            }

            tvDayLabel.setText(dayOfWeekNames[i] + "\n" + sdfDayMonth.format(cal.getTime()));
            tvDayLabel.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tvDayLabel.setTextSize(11);
            tvDayLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            rowLayout.addView(tvDayLabel);

            // 3 Shift buttons (Ca 1, Ca 2, Ca 3)
            for (String shiftCode : shiftCodes) {
                String key = workDate + "_" + shiftCode;

                Button btnCell = new AppCompatButton(this);
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(0, 110, 1.0f);
                btnLp.setMargins(4, 0, 4, 0);
                btnCell.setLayoutParams(btnLp);
                btnCell.setPadding(4, 0, 4, 0);
                btnCell.setTextSize(11);

                String scheduledRole = dbHelper.getStaffScheduledRole(staffId, workDate, shiftCode);

                if (scheduledRole != null) {
                    // Officially Scheduled!
                    btnCell.setBackgroundResource(R.drawable.bg_btn_primary);
                    btnCell.setTextColor(ContextCompat.getColor(this, R.color.bg_white));
                    btnCell.setText("GIU_CASH".equalsIgnoreCase(scheduledRole) ? "💵 Cash" : "☕ Pha");
                    btnCell.setEnabled(false);
                } else if (localSelectedKeys.contains(key)) {
                    // Locally or DB Registered "Rảnh"
                    btnCell.setBackgroundResource(R.drawable.bg_badge);
                    btnCell.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
                    btnCell.setText("✋ Rảnh");
                    btnCell.setOnClickListener(v -> {
                        localSelectedKeys.remove(key);
                        btnCell.setBackgroundResource(R.drawable.bg_input);
                        btnCell.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                        btnCell.setText("—");
                    });
                } else {
                    // Empty
                    btnCell.setBackgroundResource(R.drawable.bg_input);
                    btnCell.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                    btnCell.setText("—");
                    btnCell.setOnClickListener(v -> {
                        localSelectedKeys.add(key);
                        btnCell.setBackgroundResource(R.drawable.bg_badge);
                        btnCell.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
                        btnCell.setText("✋ Rảnh");
                    });
                }

                rowLayout.addView(btnCell);
            }

            containerWeekGridRows.addView(rowLayout);
        }
    }

    private void calculateWeekDates() {
        currentWeekDates.clear();
        Calendar cal = Calendar.getInstance();

        if (isNextWeek) {
            cal.add(Calendar.WEEK_OF_YEAR, 1);
        }

        // Set to Monday of the target week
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

    private void handleCheckIn() {
        int selectedShiftIndex = spCheckInShiftCode.getSelectedItemPosition();
        int selectedRoleIndex = spCheckInRoleSlot.getSelectedItemPosition();

        if (selectedShiftIndex < 0 || selectedRoleIndex < 0) return;

        String shiftCode = shiftCodes[selectedShiftIndex];
        String roleSlot = roleSlots[selectedRoleIndex];

        if ("PHA_CHE".equalsIgnoreCase(roleSlot)) {
            long result = dbHelper.checkInShift(sessionManager.getUserId(), shiftCode, "PHA_CHE", 0, "Nhận ca Pha chế");
            if (result != -1) {
                Toast.makeText(this, "🟢 Check-in vị trí Pha chế thành công!", Toast.LENGTH_SHORT).show();
                refreshShiftData();
            } else {
                Toast.makeText(this, "Bạn đã ở trong ca trực rồi!", Toast.LENGTH_SHORT).show();
            }
        } else {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Check-in Vị trí Giữ Cash");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40, 20, 40, 10);

            TextView tvHint = new TextView(this);
            tvHint.setText("Nhập số tiền mặt lẻ đầu ca nhận bàn giao (VNĐ):");
            tvHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            layout.addView(tvHint);

            EditText edtOpeningCash = new EditText(this);
            edtOpeningCash.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            edtOpeningCash.setText("500000");
            edtOpeningCash.setBackgroundResource(R.drawable.bg_input);
            edtOpeningCash.setPadding(20, 20, 20, 20);
            layout.addView(edtOpeningCash);

            TextView tvNoteHint = new TextView(this);
            tvNoteHint.setText("\nGhi chú nhận két (nếu có):");
            tvNoteHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            layout.addView(tvNoteHint);

            EditText edtNote = new EditText(this);
            edtNote.setHint("VD: Tiền lẻ đủ 500k, két khớp...");
            edtNote.setBackgroundResource(R.drawable.bg_input);
            edtNote.setPadding(20, 20, 20, 20);
            layout.addView(edtNote);

            builder.setView(layout);

            builder.setPositiveButton("🟢 Mở ca ngay", (dialog, which) -> {
                String cashStr = edtOpeningCash.getText().toString().trim();
                int openingCash = cashStr.isEmpty() ? 500000 : Integer.parseInt(cashStr);
                String note = edtNote.getText().toString().trim();

                long result = dbHelper.checkInShift(sessionManager.getUserId(), shiftCode, "GIU_CASH", openingCash, note);
                if (result != -1) {
                    Toast.makeText(this, "🟢 Check-in vị trí Giữ Cash thành công!", Toast.LENGTH_SHORT).show();
                    refreshShiftData();
                } else {
                    Toast.makeText(this, "Bạn đã ở trong ca trực rồi!", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
            builder.create().show();
        }
    }

    private void handleCheckOut() {
        if (currentActiveShift == null) return;

        boolean isPhaChe = currentActiveShift.getNote() != null && currentActiveShift.getNote().contains("[PHA_CHE]");

        if (isPhaChe) {
            ShiftLog completedLog = dbHelper.checkOutShift(currentActiveShift.getId(), 0, "Kết ca Pha chế");
            if (completedLog != null) {
                showHandoverReportDialog(completedLog);
                refreshShiftData();
            } else {
                Toast.makeText(this, "Kết ca thất bại!", Toast.LENGTH_SHORT).show();
            }
        } else {
            int cashSales = dbHelper.calculateCashSalesSince(currentActiveShift.getCheckInTime());
            int expectedCash = currentActiveShift.getOpeningCash() + cashSales;

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Check-out Kết ca Giữ Cash");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(40, 20, 40, 10);

            TextView tvInfo = new TextView(this);
            tvInfo.setText("💰 Tiền lẻ đầu ca: " + FormatUtils.formatCurrency(currentActiveShift.getOpeningCash()) +
                    "\n💵 Thu tiền mặt trong ca: " + FormatUtils.formatCurrency(cashSales) +
                    "\n🎯 TỔNG TIỀN MẶT KỲ VỌNG TRONG KÉT: " + FormatUtils.formatCurrency(expectedCash) + "\n");
            tvInfo.setTextColor(ContextCompat.getColor(this, R.color.accent_green));
            tvInfo.setTextSize(14);
            layout.addView(tvInfo);

            TextView tvHint = new TextView(this);
            tvHint.setText("Nhập tổng tiền mặt thực tế đếm được trong két:");
            tvHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            layout.addView(tvHint);

            EditText edtClosingCash = new EditText(this);
            edtClosingCash.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            edtClosingCash.setText(String.valueOf(expectedCash));
            edtClosingCash.setBackgroundResource(R.drawable.bg_input);
            edtClosingCash.setPadding(20, 20, 20, 20);
            layout.addView(edtClosingCash);

            TextView tvNoteHint = new TextView(this);
            tvNoteHint.setText("\nGhi chú bàn giao két:");
            tvNoteHint.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            layout.addView(tvNoteHint);

            EditText edtHandoverNote = new EditText(this);
            edtHandoverNote.setHint("VD: Két tiền khớp 100%...");
            edtHandoverNote.setBackgroundResource(R.drawable.bg_input);
            edtHandoverNote.setPadding(20, 20, 20, 20);
            layout.addView(edtHandoverNote);

            builder.setView(layout);

            builder.setPositiveButton("🔴 Bàn giao & Kết ca", (dialog, which) -> {
                String closingStr = edtClosingCash.getText().toString().trim();
                int closingCash = closingStr.isEmpty() ? expectedCash : Integer.parseInt(closingStr);
                String handoverNote = edtHandoverNote.getText().toString().trim();

                ShiftLog completedLog = dbHelper.checkOutShift(currentActiveShift.getId(), closingCash, handoverNote);
                if (completedLog != null) {
                    showHandoverReportDialog(completedLog);
                    refreshShiftData();
                } else {
                    Toast.makeText(this, "Kết ca thất bại!", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
            builder.create().show();
        }
    }

    private void showHandoverReportDialog(ShiftLog log) {
        StringBuilder sb = new StringBuilder();
        sb.append("📋 BIÊN BẢN BÀN GIAO KẾT CA\n\n");
        sb.append("👤 Nhân viên: ").append(log.getStaffName()).append("\n");
        sb.append("🕒 Ca làm: ").append(WorkSchedule.getShiftLabel(log.getShiftCode())).append("\n");
        sb.append("⏱ Thời lượng làm: ").append(log.getWorkHours()).append(" giờ\n");
        sb.append("💰 Tiền lương ca vừa nhận: ").append(FormatUtils.formatCurrency(log.getWageEarned())).append("\n\n");

        boolean isPhaChe = log.getNote() != null && log.getNote().contains("[PHA_CHE]");
        if (isPhaChe) {
            sb.append("☕ Vị trí Pha chế: Đã hoàn thành nhiệm vụ ca trực!\n");
        } else {
            sb.append("--- ĐỐI SOÁT KẾT QUẢ KÉT TIỀN ---\n");
            sb.append("💵 Tiền lẻ nhận đầu ca: ").append(FormatUtils.formatCurrency(log.getOpeningCash())).append("\n");
            sb.append("🛍 Doanh thu tiền mặt bán được: ").append(FormatUtils.formatCurrency(log.getCashSales())).append("\n");
            sb.append("🎯 Tiền mặt thực tế đếm được: ").append(FormatUtils.formatCurrency(log.getClosingCash())).append("\n");

            int diff = log.getCashDifference();
            if (diff == 0) {
                sb.append("STATUS: ✔ Khớp quỹ tiền mặt 100% (0đ)\n");
            } else if (diff < 0) {
                sb.append("STATUS: 🚨 LỆCH THIẾU ").append(FormatUtils.formatCurrency(Math.abs(diff))).append("\n");
            } else {
                sb.append("STATUS: ➕ DƯ TIỀN ").append(FormatUtils.formatCurrency(diff)).append("\n");
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Chốt ca & Tính lương thành công!")
                .setMessage(sb.toString())
                .setPositiveButton("Đã hiểu", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void handleSaveWeeklyRegistrations() {
        String note = edtWeeklyNote.getText().toString().trim();
        List<String> selectedKeysList = new ArrayList<>(localSelectedKeys);

        dbHelper.saveWeeklyRegistrations(sessionManager.getUserId(), currentWeekDates, selectedKeysList, note);
        Toast.makeText(this, "Đã lưu lịch rảnh tuần thành công!", Toast.LENGTH_SHORT).show();
        refreshShiftData();
    }
}
