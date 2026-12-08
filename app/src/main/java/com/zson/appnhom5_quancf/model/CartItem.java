package com.zson.appnhom5_quancf.model;

public class CartItem {
    private Product product;
    private String size; // "S", "M", "L"
    private String toppings;
    private int extraPrice;
    private int quantity;

    public CartItem() {
    }

    public CartItem(Product product, String size, String toppings, int extraPrice, int quantity) {
        this.product = product;
        this.size = size;
        this.toppings = toppings;
        this.extraPrice = extraPrice;
        this.quantity = quantity;
    }

    public int getUnitPrice() {
        int basePrice = (product != null) ? product.getPrice() : 0;
        return basePrice + extraPrice;
    }

    public int getTotalPrice() {
        return getUnitPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getToppings() {
        return toppings;
    }

    public void setToppings(String toppings) {
        this.toppings = toppings;
    }

    public int getExtraPrice() {
        return extraPrice;
    }

    public void setExtraPrice(int extraPrice) {
        this.extraPrice = extraPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
