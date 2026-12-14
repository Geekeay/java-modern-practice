package com.ganesh.practice.patterns.srp;

import com.ganesh.practice.patterns.Order;

public class OrderNotifier {
    public void sendConfirmation(Order order) {
        System.out.println("Email sent for : " + order);
    }
}
