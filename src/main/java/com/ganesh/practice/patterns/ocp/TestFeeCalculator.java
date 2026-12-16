package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;


import java.util.Map;

public class TestFeeCalculator {
    public static void main(String[] args) {
        Map<String, FeeRule> rules = Map.of(
                "STANDARD", new StandardFeeRule(),
                "EXPRESS", new ExpressFeeRule(),
                "BUSINESS", new BusinessFeeRule(),
                "OVERNIGHT", new OvernightFeeRule(),
                "PICKUP", ord -> {
                    System.out.println("PICKUP rule lambda implementation of fee() called");

                    return 0.0;}
        );
        FeeCalculator feeCalculator = new FeeCalculator(rules);
        feeCalculator.fee(new Order(2, "Ganesh", 450.23,"NEW"), "STANDARD");
        feeCalculator.fee(new Order(3, "John", 89.89,"NEW"), "EXPRESS");
        feeCalculator.fee(new Order(4, "Raja", 1240.57,"NEW"), "BUSINESS");

        feeCalculator.fee(new Order(5, "Ramesh", 140.09,"NEW"), "OVERNIGHT");
        feeCalculator.fee(new Order(6, "Krishna", 120.65,"NEW"), "PICKUP");
    }
}
