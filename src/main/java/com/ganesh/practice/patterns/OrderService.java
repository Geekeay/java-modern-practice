package com.ganesh.practice.patterns;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OrderService {
    private static final List<Order> ORDERS = new ArrayList<>();
    private static final Random RANDOM = new Random();
    public  OrderService() {
    }
    public Order placeOrder(String customer, double amount) {
        Order order = null;
        if (validateOrder(customer, amount)) {
            order = saveOrder(customer, amount);
            printEmail(order);
        }
        return order;
    }

    private boolean validateOrder(String customer, double amount) {
        System.out.printf("Order validated for customer %s and amount %f: \n", customer, amount);
        return !(customer == null || customer.isEmpty() || amount <= 0);
    }

    private Order saveOrder(String customer, double amount) {
        Order order = new Order(RANDOM.nextInt(100000), customer, amount,"NEW");
        ORDERS.add(order);
        System.out.println("Order Saved "+order);
        return order;
    }
    private void printEmail(Order order) {
        System.out.println("Email sent for : " + order);
    }
}
