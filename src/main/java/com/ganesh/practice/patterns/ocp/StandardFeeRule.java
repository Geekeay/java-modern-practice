package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

public class StandardFeeRule implements FeeRule {

    @Override
    public double fee(Order order) {
        System.out.println(this.getClass().getSimpleName() + ".fee() called");
        return 5.0;
    }
}
