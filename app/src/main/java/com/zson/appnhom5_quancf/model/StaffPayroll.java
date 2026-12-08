package com.zson.appnhom5_quancf.model;

public class StaffPayroll {
    private int staffId;
    private String fullName;
    private String username;
    private String staffLevel;
    private int hourlyRate;
    private int totalShifts;
    private double totalHours;
    private int lateCount;
    private int totalWage;

    public StaffPayroll() {
    }

    public StaffPayroll(int staffId, String fullName, String username, String staffLevel, int hourlyRate, int totalShifts, double totalHours, int lateCount, int totalWage) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.username = username;
        this.staffLevel = staffLevel;
        this.hourlyRate = hourlyRate;
        this.totalShifts = totalShifts;
        this.totalHours = totalHours;
        this.lateCount = lateCount;
        this.totalWage = totalWage;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStaffLevel() {
        return staffLevel;
    }

    public void setStaffLevel(String staffLevel) {
        this.staffLevel = staffLevel;
    }

    public int getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(int hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public int getTotalShifts() {
        return totalShifts;
    }

    public void setTotalShifts(int totalShifts) {
        this.totalShifts = totalShifts;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(double totalHours) {
        this.totalHours = totalHours;
    }

    public int getLateCount() {
        return lateCount;
    }

    public void setLateCount(int lateCount) {
        this.lateCount = lateCount;
    }

    public int getTotalWage() {
        return totalWage;
    }

    public void setTotalWage(int totalWage) {
        this.totalWage = totalWage;
    }
}
