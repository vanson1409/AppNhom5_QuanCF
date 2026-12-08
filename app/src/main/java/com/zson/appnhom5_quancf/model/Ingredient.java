package com.zson.appnhom5_quancf.model;

public class Ingredient {
    private int id;
    private String name;
    private String category; // "Cà phê & Trà", "Sữa & Kem", "Topping & Mứt", "Bao bì & Ly"
    private String unit; // "g", "ml", "cái"
    private double stockQuantity;
    private double minStock;
    private int unitCost; // Giá nhập/giá vốn trên 1 đơn vị tính

    public Ingredient() {
    }

    public Ingredient(int id, String name, String category, String unit, double stockQuantity, double minStock, int unitCost) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.stockQuantity = stockQuantity;
        this.minStock = minStock;
        this.unitCost = unitCost;
    }

    public Ingredient(String name, String category, String unit, double stockQuantity, double minStock, int unitCost) {
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.stockQuantity = stockQuantity;
        this.minStock = minStock;
        this.unitCost = unitCost;
    }

    public boolean isLowStock() {
        return stockQuantity <= minStock;
    }

    public boolean isOutOfStock() {
        return stockQuantity <= 0;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(double stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public double getMinStock() {
        return minStock;
    }

    public void setMinStock(double minStock) {
        this.minStock = minStock;
    }

    public int getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(int unitCost) {
        this.unitCost = unitCost;
    }
}
