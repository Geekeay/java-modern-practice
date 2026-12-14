package com.ganesh.practice.patterns.srp;

import com.ganesh.practice.patterns.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class OrderRepository {
    private List<Order> orderList = new ArrayList<>();
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    public OrderRepository(List<Order> orders) {
        if(orders != null && !orders.isEmpty())
            this.orderList = orders;
        else
            this.orderList = new ArrayList<>();
    }

    public Order save(String customer, double amount) {
        Order order = new Order(NEXT_ID.incrementAndGet(), customer, amount,"NEW");
        this.orderList.add(order);
        System.out.println("Order Saved "+order);
        return order;
    }
}
