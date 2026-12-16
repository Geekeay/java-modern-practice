package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;

public class FeeCalculatorSwitch {
    public double fee(Order o, String type){
        return switch(type){
            case "STANDARD" -> 5.0;
            case "EXPRESS" -> 15.0;
            case "BUSINESS" -> o.getAmount() * 0.02;
            default -> throw new IllegalArgumentException("Unexpected value: " + type);
        };
    }
}
