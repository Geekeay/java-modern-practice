package com.ganesh.practice.patterns.srp;

import com.ganesh.practice.patterns.Order;

public class OrderService {

    private final OrderNotifier orderNotifier;
    private final OrderValidator orderValidator;
    private final OrderRepository orderRepository;

    public  OrderService(OrderNotifier orderNotifier, OrderValidator orderValidator, OrderRepository orderRepository) {
        this.orderNotifier = orderNotifier;
        this.orderValidator = orderValidator;
        this.orderRepository = orderRepository;
    }
    public Order placeOrder(String customer, double amount) {
        Order order = null;
        if (this.orderValidator.isValid(customer, amount)) {
            order =  this.orderRepository.save(customer, amount);
            this.orderNotifier.sendConfirmation(order);
        }
        return order;
    }

}
