package com.zson.appnhom5_quancf.model;

public class StockTransaction {
    private int id;
    private int ingredientId;
    private String ingredientName;
    private String unit;
    private String type; // "NHAP_KHO", "XUAT_PHA_CHE", "XUAT_HUY"
    private double quantity;
    private int totalCost;
    private String note;
    private String createdAt;
    private int staffId;
    private String staffName;

    public StockTransaction() {
    }

    public StockTransaction(int id, int ingredientId, String ingredientName, String unit, String type, double quantity, int totalCost, String note, String createdAt, int staffId, String staffName) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.unit = unit;
        this.type = type;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.note = note;
        this.createdAt = createdAt;
        this.staffId = staffId;
        this.staffName = staffName;
    }

    public StockTransaction(int ingredientId, String type, double quantity, int totalCost, String note, String createdAt, int staffId) {
        this.ingredientId = ingredientId;
        this.type = type;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.note = note;
        this.createdAt = createdAt;
        this.staffId = staffId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(int ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public int getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(int totalCost) {
        this.totalCost = totalCost;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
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
}
