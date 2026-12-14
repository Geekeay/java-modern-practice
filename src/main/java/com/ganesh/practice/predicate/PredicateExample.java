package com.ganesh.practice.predicate;

import java.util.function.Predicate;
import java.util.ArrayList;
import  java.util.List;

public class PredicateExample {
    static void main() {
        System.out.println();
        Predicate<Order> isPaidOrderRule = Order::isPrePaid;
        Predicate<Order> dormundOrderRule = ord -> "DORTMUND".equals(ord.getCity());

        Predicate<Order> isPaidDortmundOrder = isPaidOrderRule.and(dormundOrderRule);
        Order order1 = new Order(150, 10, "DORTMUND", true);

        System.out.println(order1);
        System.out.println("Is a Dortmund Paid Order (City = Dortmund and isPrePaid = true) : "+ isPaidDortmundOrder.test(order1)+" \n");

        Predicate<Order> isPremiumOrder = (ord -> ord.getAmount() > 200 || ord.getQty() > 10);

        Order order2 = new Order(150, 100, "MUNICH", false);

        System.out.println(order2);
        System.out.println("Is a isPremiumOrder Order (Amount > 200 or Qty > 10) : "+isPremiumOrder.test(order2)+" \n");


        // using Filter
        List<Order> allOrders = List.of(
                new Order(50,10,"BERN",true),
                new Order(150,15,"HAMBURG",false),
                new Order(250, 20,"DORTMUND",true),
                new Order(75, 10,"DORTMUND",false)
        );


        System.out.println();
        System.out.println("All Orders :");
        allOrders.forEach(System.out::println);

        System.out.println();
        System.out.println("Filtered - Dortmund Paid Orders (City = Dortmund and isPrePaid = true) :");
        allOrders.stream().filter(isPaidOrderRule).filter(dormundOrderRule).forEach(System.out::println);

        System.out.println();
        System.out.println("Filtered - Bulk Orders (qty > 10) :");
        allOrders.stream().filter(ord -> ord.getQty() > 10 ).forEach(System.out::println);


        //Filter using predicate list rules and use rule from list

        List<Predicate<Order>> orderRuleList = new ArrayList<>();

        orderRuleList.add(ord -> ord.getAmount() > 100);
        orderRuleList.add(ord -> ord.getQty() > 10);

        System.out.println();
        System.out.println("Filtered - High Value Orders (amount > 100) :");
        allOrders.stream().filter(orderRuleList.get(0)).forEach(System.out::println);

        // List of predicates with all match

        List<Predicate<Order>> premiumOrderValidationRules = List.of(
                ord -> ord.getQty()>10,
                Order::isPrePaid,
                ord -> ord.getAmount()>100
        );

        Order ord3 = new Order(250, 20,"DORTMUND",true);
        System.out.println();
        System.out.println(ord3);

        boolean result  = premiumOrderValidationRules.stream().allMatch(rule -> rule.test(ord3));
        System.out.println("Is Premium Order Validation Rule Succeeded ? : " + result);


        // Direct evaluation using .test()
        List<Predicate<Order>> captured = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int limit = i * 100;
            captured.add(o -> o.getAmount() > limit);
        }
        System.out.println();
        Order sampleOrder = new Order(150);

        System.out.println(sampleOrder);
        boolean matchesFirst = captured.get(0).test(sampleOrder);  // true  (150 > 0)
        boolean matchesThird = captured.get(2).test(sampleOrder);  // false (150 > 200)
        System.out.println("150 > 0: " + matchesFirst);
        System.out.println("150 > 200: " + matchesThird);

    }

}
