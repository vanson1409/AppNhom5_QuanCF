package com.zson.appnhom5_quancf.model;

public class ShiftLog {
    private int id;
    private int staffId;
    private String staffName;
    private String shiftCode; // "CA_1", "CA_2", "CA_3"
    private String workDate; // yyyy-MM-dd
    private String checkInTime;
    private String checkOutTime;
    private String attendanceStatus; // "DUNG_GIO", "DI_TRE"
    private int lateMinutes;
    private double workHours;
    private int openingCash;
    private int cashSales;
    private int closingCash;
    private int cashDifference;
    private int wageEarned;
    private String note;
    private String status; // "DANG_TRUC", "DA_KET_CA"

    public ShiftLog() {
    }

    public ShiftLog(int id, int staffId, String staffName, String shiftCode, String workDate, String checkInTime, String checkOutTime, String attendanceStatus, int lateMinutes, double workHours, int openingCash, int cashSales, int closingCash, int cashDifference, int wageEarned, String note, String status) {
        this.id = id;
        this.staffId = staffId;
        this.staffName = staffName;
        this.shiftCode = shiftCode;
        this.workDate = workDate;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.attendanceStatus = attendanceStatus;
        this.lateMinutes = lateMinutes;
        this.workHours = workHours;
        this.openingCash = openingCash;
        this.cashSales = cashSales;
        this.closingCash = closingCash;
        this.cashDifference = cashDifference;
        this.wageEarned = wageEarned;
        this.note = note;
        this.status = status;
    }

    public ShiftLog(int staffId, String shiftCode, String workDate, String checkInTime, String attendanceStatus, int lateMinutes, int openingCash, String note, String status) {
        this.staffId = staffId;
        this.shiftCode = shiftCode;
        this.workDate = workDate;
        this.checkInTime = checkInTime;
        this.attendanceStatus = attendanceStatus;
        this.lateMinutes = lateMinutes;
        this.openingCash = openingCash;
        this.note = note;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getShiftCode() {
        return shiftCode;
    }

    public void setShiftCode(String shiftCode) {
        this.shiftCode = shiftCode;
    }

    public String getWorkDate() {
        return workDate;
    }

    public void setWorkDate(String workDate) {
        this.workDate = workDate;
    }

    public String getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(String checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public int getLateMinutes() {
        return lateMinutes;
    }

    public void setLateMinutes(int lateMinutes) {
        this.lateMinutes = lateMinutes;
    }

    public double getWorkHours() {
        return workHours;
    }

    public void setWorkHours(double workHours) {
        this.workHours = workHours;
    }

    public int getOpeningCash() {
        return openingCash;
    }

    public void setOpeningCash(int openingCash) {
        this.openingCash = openingCash;
    }

    public int getCashSales() {
        return cashSales;
    }

    public void setCashSales(int cashSales) {
        this.cashSales = cashSales;
    }

    public int getClosingCash() {
        return closingCash;
    }

    public void setClosingCash(int closingCash) {
        this.closingCash = closingCash;
    }

    public int getCashDifference() {
        return cashDifference;
    }

    public void setCashDifference(int cashDifference) {
        this.cashDifference = cashDifference;
    }

    public int getWageEarned() {
        return wageEarned;
    }

    public void setWageEarned(int wageEarned) {
        this.wageEarned = wageEarned;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
