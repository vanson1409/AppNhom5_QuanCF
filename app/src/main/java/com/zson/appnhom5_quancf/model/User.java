package com.zson.appnhom5_quancf.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role; // "USER", "STAFF", "ADMIN"
    private boolean isActive = true;
    private int hourlyRate = 17000; // Mức lương giờ mặc định thử việc (VNĐ)
    private String staffLevel = "THU_VIEC"; // "THU_VIEC", "CHINH_THUC", "LAU_NAM"

    public User() {
    }

    public User(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;
        this.hourlyRate = "STAFF".equalsIgnoreCase(role) ? 17000 : 0;
        this.staffLevel = "THU_VIEC";
    }

    public User(String username, String password, String fullName, String role, int hourlyRate) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;
        this.hourlyRate = hourlyRate;
        this.staffLevel = "THU_VIEC";
    }

    public User(int id, String username, String password, String fullName, String role, boolean isActive) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.hourlyRate = "STAFF".equalsIgnoreCase(role) ? 17000 : 0;
        this.staffLevel = "THU_VIEC";
    }

    public User(String username, String password, String fullName, String role, boolean isActive) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.hourlyRate = "STAFF".equalsIgnoreCase(role) ? 17000 : 0;
        this.staffLevel = "THU_VIEC";
    }

    public User(int id, String username, String password, String fullName, String role, boolean isActive, int hourlyRate) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.hourlyRate = hourlyRate;
        this.staffLevel = "THU_VIEC";
    }

    public User(String username, String password, String fullName, String role, boolean isActive, int hourlyRate) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.hourlyRate = hourlyRate;
        this.staffLevel = "THU_VIEC";
    }

    public User(int id, String username, String password, String fullName, String role, boolean isActive, int hourlyRate, String staffLevel) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.hourlyRate = hourlyRate;
        this.staffLevel = staffLevel != null ? staffLevel : "THU_VIEC";
    }

    public static String getStaffLevelLabel(String level) {
        if (level == null) return "🌱 Thử việc";
        switch (level.trim().toUpperCase()) {
            case "LAU_NAM":
                return "👑 Lâu năm";
            case "CHINH_THUC":
                return "⭐ Chính thức";
            case "THU_VIEC":
            default:
                return "🌱 Thử việc";
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(int hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public String getStaffLevel() {
        return staffLevel;
    }

    public void setStaffLevel(String staffLevel) {
        this.staffLevel = staffLevel;
    }
}
