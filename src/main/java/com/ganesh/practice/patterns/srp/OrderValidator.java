package com.ganesh.practice.patterns.srp;

public class OrderValidator {
    public boolean isValid(String customer, double amount) {
        System.out.printf("Order validation for customer %s and amount %f is %b:  \n", customer, amount, !(customer == null || customer.isBlank() || amount <= 0));
        return !(customer == null || customer.isBlank() || amount <= 0);
    }
}
