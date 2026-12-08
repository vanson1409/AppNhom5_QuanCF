package com.zson.appnhom5_quancf.model;

public class RecipeItem {
    private int id;
    private int productId;
    private int ingredientId;
    private String ingredientName;
    private String unit;
    private double quantityRequired;
    private double currentStock;

    public RecipeItem() {
    }

    public RecipeItem(int id, int productId, int ingredientId, String ingredientName, String unit, double quantityRequired, double currentStock) {
        this.id = id;
        this.productId = productId;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.unit = unit;
        this.quantityRequired = quantityRequired;
        this.currentStock = currentStock;
    }

    public RecipeItem(int productId, int ingredientId, double quantityRequired) {
        this.productId = productId;
        this.ingredientId = ingredientId;
        this.quantityRequired = quantityRequired;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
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

    public double getQuantityRequired() {
        return quantityRequired;
    }

    public void setQuantityRequired(double quantityRequired) {
        this.quantityRequired = quantityRequired;
    }

    public double getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(double currentStock) {
        this.currentStock = currentStock;
    }
}
