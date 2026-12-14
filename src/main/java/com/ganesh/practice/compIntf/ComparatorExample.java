package com.ganesh.practice.compIntf;

import java.util.*;
import java.util.stream.IntStream;
import java.util.Comparator;
public class ComparatorExample {
    static void main() {
        List<Order> li = new ArrayList<>();
        IntStream.range(1,6).forEach(i -> li.add(new Order((i%2)*4*1.5, 10*(i%3),(i%2)*4,i)));

        printList(li);
        Collections.sort(li, new Comparator<Order>() {
            @Override
            public int compare(Order o1, Order o2) {
                return Double.compare(o1.getPrice(),o2.getPrice());
            }
        });
        System.out.println(" Order by price \n");
        printList(li);

        Collections.sort(li, new Comparator<Order>() {
            @Override
            public int compare(Order o1, Order o2) {
                return Integer.compare(o1.getQty(), o2.getQty());
            }
        });

        System.out.println("Order by Qty : \n");
        printList(li);

    }
    public static void printList(List<Order> li){
        for(Order ord:li){
            System.out.println(ord);
        }
    }

}

