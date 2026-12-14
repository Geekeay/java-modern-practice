package com.ganesh.practice.patterns.srp;

public class OrderValidator {
    public boolean isValid(String customer, double amount) {
        boolean valid = customer != null && !customer.isBlank() && amount > 0;
        System.out.printf("Order validation for customer %s and amount %.2f is %b%n", customer, amount, valid);
        return valid;
    }
}
