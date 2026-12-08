package com.zson.appnhom5_quancf.utils;

import com.zson.appnhom5_quancf.model.CartItem;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private final List<CartItem> cartItems;
    private String discountCode = "";

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void addToCart(CartItem newItem) {
        if (newItem == null || newItem.getProduct() == null) {
            return;
        }

        for (CartItem item : cartItems) {
            if (item.getProduct() != null &&
                    item.getProduct().getId() == newItem.getProduct().getId() &&
                    isSameString(item.getSize(), newItem.getSize()) &&
                    isSameString(item.getToppings(), newItem.getToppings())) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        cartItems.add(newItem);
    }

    private boolean isSameString(String s1, String s2) {
        if (s1 == null) s1 = "";
        if (s2 == null) s2 = "";
        return s1.trim().equalsIgnoreCase(s2.trim());
    }

    public void updateQuantity(int index, int newQuantity) {
        if (index >= 0 && index < cartItems.size()) {
            if (newQuantity <= 0) {
                cartItems.remove(index);
            } else {
                cartItems.get(index).setQuantity(newQuantity);
            }
        }
    }

    public void removeFromCart(int index) {
        if (index >= 0 && index < cartItems.size()) {
            cartItems.remove(index);
        }
    }

    public void clearCart() {
        cartItems.clear();
        discountCode = "";
    }

    public int getSubtotal() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public boolean applyDiscountCode(String code) {
        if (code == null) {
            discountCode = "";
            return false;
        }
        String cleanCode = code.trim().toUpperCase();
        if (cleanCode.equals("NHOM5") || cleanCode.equals("GIAM10K") || cleanCode.equals("SVTDMU")) {
            discountCode = cleanCode;
            return true;
        } else {
            discountCode = "";
            return false;
        }
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public int getDiscountAmount() {
        int subtotal = getSubtotal();
        if (subtotal <= 0 || discountCode == null || discountCode.isEmpty()) {
            return 0;
        }

        switch (discountCode) {
            case "NHOM5":
                return (int) (subtotal * 0.15);
            case "GIAM10K":
                return Math.min(10000, subtotal);
            case "SVTDMU":
                return (int) (subtotal * 0.20);
            default:
                return 0;
        }
    }

    public int getFinalTotal() {
        int finalTotal = getSubtotal() - getDiscountAmount();
        return Math.max(0, finalTotal);
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }
}
