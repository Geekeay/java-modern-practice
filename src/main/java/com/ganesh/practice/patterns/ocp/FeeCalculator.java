package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

import java.util.Map;

public class FeeCalculator {
    private final Map<String, FeeRule> rules;

    public FeeCalculator(Map<String, FeeRule> rules) {
        this.rules = rules;
    }

    public double fee(Order order, String type) {
        FeeRule rule = rules.get(type);
        if (rule == null) { throw new IllegalArgumentException("Unknown fee type: " + type); }
        double feeAmount = rule.fee(order);

        System.out.printf("Fee Amount : %.2f \n" ,feeAmount);
        System.out.println();
        return feeAmount;
    }
}

