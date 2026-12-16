package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

public class BusinessFeeRule implements FeeRule {

    @Override
    public double fee(Order order) {
        System.out.println(this.getClass().getSimpleName() + ".fee() called");
        return order.getAmount()*0.02;
    }
}
