package com.zson.appnhom5_quancf.model;

public class Product {
    private int id;
    private String name;
    private String category;
    private int price;
    private String description;
    private String imageResName;
    private boolean isAvailable = true; // true: còn hàng, false: tạm hết

    public Product() {
    }

    public Product(int id, String name, String category, int price, String description, String imageResName, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.imageResName = imageResName;
        this.isAvailable = isAvailable;
    }

    public Product(int id, String name, String category, int price, String description, String imageResName) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.imageResName = imageResName;
        this.isAvailable = true;
    }

    public Product(String name, String category, int price, String description, String imageResName) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.imageResName = imageResName;
        this.isAvailable = true;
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

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageResName() {
        return imageResName;
    }

    public void setImageResName(String imageResName) {
        this.imageResName = imageResName;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
