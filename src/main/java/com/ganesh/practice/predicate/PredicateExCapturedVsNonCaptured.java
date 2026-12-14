package com.ganesh.practice.predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class PredicateExCapturedVsNonCaptured {

    public static void main(String[] args) {
        // 1. Non-capturing: the same line runs 3 times
        List<Predicate<Order>> predicateOrderClassList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            predicateOrderClassList.add(o -> o.getAmount() > 100);
        }

        System.out.println("plain same instance: " + (predicateOrderClassList.get(0) == predicateOrderClassList.get(1))); // true

        Order sampleOrder = new Order(150);

        System.out.println("Is Order amount > 100 : "+predicateOrderClassList.get(0).test(sampleOrder));

        // 2. Capturing: the same line runs 3 times, with a different limit each time
        List<Predicate<Order>> captured = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int limit = i * 100;
            captured.add(o -> o.getAmount() > limit);
        }
        System.out.println("captured same instance: " + (captured.get(0) == captured.get(1))); // false




    }
}