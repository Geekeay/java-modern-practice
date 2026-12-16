package com.ganesh.practice.patterns.ocp;

import com.ganesh.practice.patterns.Order;
@FunctionalInterface
public interface FeeRule {
    double fee(Order order);
}
