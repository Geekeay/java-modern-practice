package com.ganesh.practice.compIntf;

class Order {
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getpId() {
        return pId;
    }

    public void setpId(int pId) {
        this.pId = pId;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    int id;
    int pId;
    int qty;
    double price;

    Order(double price, int qty, int pId, int id) {
        this.price = price;
        this.qty = qty;
        this.pId = pId;
        this.id = id;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", pId=" + pId +
                ", qty=" + qty +
                ", price=" + price +
                '}';
    }
}