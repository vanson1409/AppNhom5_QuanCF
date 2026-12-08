package com.zson.appnhom5_quancf.model;

public class StatItem {
    private String label;
    private int totalQuantity;
    private int totalRevenue;

    public StatItem() {
    }

    public StatItem(String label, int totalQuantity, int totalRevenue) {
        this.label = label;
        this.totalQuantity = totalQuantity;
        this.totalRevenue = totalRevenue;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(int totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
