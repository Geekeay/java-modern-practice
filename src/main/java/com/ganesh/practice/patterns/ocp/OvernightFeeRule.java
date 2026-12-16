package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

public class OvernightFeeRule implements FeeRule {

    @Override
    public double fee(Order order) {
        System.out.println(this.getClass().getSimpleName() + ".fee() called");
        return 25.0;
    }
}
