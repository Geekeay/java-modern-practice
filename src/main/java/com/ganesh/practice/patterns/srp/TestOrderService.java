package com.ganesh.practice.patterns.srp;

import java.util.ArrayList;

public class TestOrderService {
    public static void main(String[] args) {
        OrderService orderService = new OrderService(new OrderNotifier(), new OrderValidator(),   new OrderRepository(new ArrayList<>()));
        orderService.placeOrder("Ganesh", 100);
    }
}
