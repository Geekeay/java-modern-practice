package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

public class ExpressFeeRule implements FeeRule {

    @Override
    public double fee(Order order) {
        System.out.println(this.getClass().getSimpleName() + ".fee() called");
        return 15.0;
    }
}
