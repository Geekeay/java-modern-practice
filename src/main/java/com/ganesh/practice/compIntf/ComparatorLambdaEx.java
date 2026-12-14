package com.ganesh.practice.compIntf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public class ComparatorLambdaEx {
    static void main() {
        List<Order> orders = new ArrayList<>();
        IntStream.range(1,6).forEach(i -> orders.add(new Order((i%2)*4*1.5, 10*(i%3),(i%2)*4,i)));

        System.out.println();
        orders.forEach(System.out::println);

        System.out.println();
        Comparator<Order> byPrice = (ord1, ord2) -> Double.compare(ord2.getPrice(), ord1.getPrice());
        orders.sort(byPrice);
        orders.forEach(System.out::println);
    }
}
