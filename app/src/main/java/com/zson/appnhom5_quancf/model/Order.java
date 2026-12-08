package com.zson.appnhom5_quancf.model;

public class Order {
    private int id;
    private int userId;
    private String customerName;
    private String orderDate;
    private int totalAmount;
    private int discountAmount;
    private int finalAmount;
    private String paymentMethod;
    private String status; // "CHO_DUYET", "DANG_PHA", "HOAN_THANH", "DA_HUY"
    private String paymentStatus; // "CHUA_THANH_TOAN", "CHO_XAC_NHAN_QR", "DA_THANH_TOAN"

    public Order() {
    }

    public Order(int id, int userId, String customerName, String orderDate, int totalAmount, int discountAmount, int finalAmount, String paymentMethod, String status, String paymentStatus) {
        this.id = id;
        this.userId = userId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paymentStatus = paymentStatus;
    }

    public Order(int id, int userId, String customerName, String orderDate, int totalAmount, int discountAmount, int finalAmount, String paymentMethod, String status) {
        this.id = id;
        this.userId = userId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paymentStatus = "CHUA_THANH_TOAN";
    }

    public Order(int userId, String customerName, String orderDate, int totalAmount, int discountAmount, int finalAmount, String paymentMethod, String status, String paymentStatus) {
        this.userId = userId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paymentStatus = paymentStatus;
    }

    public Order(int userId, String customerName, String orderDate, int totalAmount, int discountAmount, int finalAmount, String paymentMethod, String status) {
        this.userId = userId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.discountAmount = discountAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paymentStatus = "CHUA_THANH_TOAN";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(int discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(int finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
