package com.ganesh.practice.fourInterface;

import com.ganesh.practice.fourInterface.oms.Customer;
import com.ganesh.practice.fourInterface.oms.Order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
What goes wrong: the null check is easy to forget, and then old + amount unboxes null and throws NullPointerException (section 7.2).
Fix (Java 8): Map.merge(key, value, BiFunction). If the key is missing, it stores value. If it exists, it calls your function with (old value, new value) and stores the result.
 */
public class SumAmountsByCustomer {

    static List<Order> orders = new ArrayList<>();
    static List<Customer> customers = new ArrayList<>();
    static Map<String, Double> customersTotal = new HashMap<>();


    static void main() {
        initialize();
        printCustomersTotal();

        //mapCustomerTotalsOldWay(getNewOrders());

        mapCustomerTotalsNewWay(getNewOrders());
        System.out.println();
        System.out.println("Processing......");
        System.out.println();

        printCustomersTotal();
    }

    public static void initialize() {
        orders.add(new Order(900, "P204", 14000.50, "C1"));
        orders.add(new Order(901, "P109", 15000.70, "C1"));
        orders.add(new Order(902, "P201", 12000.20, "C1"));
        orders.add(new Order(903, "P301", 21000.00, "C2"));
        orders.add(new Order(904, "P214", 14000.50, "C2"));


        String[] customers = new String[] {"C1","C2","C3"};

        double cust1Total = 0.0;
        cust1Total += orders.get(0).getPrice();
        cust1Total += orders.get(1).getPrice();
        cust1Total += orders.get(2).getPrice();

        customersTotal.put(customers[0], cust1Total);

        double cust2Total = 0.0;
        cust2Total += orders.get(3).getPrice();
        cust2Total += orders.get(4).getPrice();

        customersTotal.put(customers[1], cust2Total);

        customersTotal.put(customers[2], null);


    }
    public static List<Order> getNewOrders() {
        List<Order> ordersNew = new ArrayList<>();

        ordersNew.add(new Order(905, "P997", 10000.80, "C1"));
        ordersNew.add(new Order(906, "P673", 1000.40, "C2"));
        ordersNew.add(new Order(907, "P912", 9000.10, "C3"));
        ordersNew.add(new Order(908, "P329", 29000.00, "C2"));
        ordersNew.add(new Order(908, "P127", 91000.80, "C3"));

        return ordersNew;
    }

    public static void mapCustomerTotalsOldWay(List<Order> newOrders) {
        for (Order ord : newOrders) {
            Double custTotal = customersTotal.get(ord.getCustId());
            custTotal = custTotal != null? custTotal+ord.getPrice():ord.getPrice();
            customersTotal.put(ord.getCustId(), custTotal);
        }
    }

    public static void mapCustomerTotalsNewWay(List<Order> newOrders) {
        for (Order ord : newOrders) {
            Double custTotal = customersTotal.get(ord.getCustId());
            var ordPrice = ord.getPrice();
            customersTotal.merge(ord.getCustId(), ordPrice, (custTotalParam, ordPriceParam) -> custTotalParam + ordPriceParam);
        }
    }

    public static void printCustomersTotal() {
        for (String cId : customersTotal.keySet()) {
            System.out.println();
            System.out.print("Customer Id : " + cId);
            Double total = customersTotal.get(cId);
            System.out.print(" Total -> ");
            if (total == null) continue;


            System.out.println(total);
        }
    }

}
