package com.ganesh.practice.predicate;

public class Order {
    private final double amount;
    private int qty;
    private String city;
    private boolean isPrePaid;

    public Order(double amount) {
        this.amount = amount;
    }

    public Order(double amount, int qty, String city, boolean isPrePaid) {
        this.amount = amount;
        this.qty = qty;
        this.city = city;
        this.isPrePaid = isPrePaid;
    }

    public double getAmount() {
        return amount;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public boolean isPrePaid() {
        return isPrePaid;
    }

    public void setPrePaid(boolean prePaid) {
        isPrePaid = prePaid;
    }

    @Override
    public String toString() {
        return "Order{" +
                "amount=" + amount +
                ", qty=" + qty +
                ", city='" + city + '\'' +
                ", isPrePaid=" + isPrePaid +
                '}';
    }
}