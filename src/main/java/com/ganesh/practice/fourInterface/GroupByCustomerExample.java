package com.ganesh.practice.fourInterface;

import com.ganesh.practice.fourInterface.oms.Customer;
import com.ganesh.practice.fourInterface.oms.Order;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
What goes wrong: five lines of get, null check and put for one idea: "the customer's list, created if missing". It's written slightly differently in every project. Forget the put and orders silently disappear into a list nobody stored.
Fix (Java 8): Map.computeIfAbsent(key, Function). If the key is missing, it calls your function with the key, stores the result, and returns it. If the key exists, it returns the existing value and never calls the function.
 */

public class GroupByCustomerExample {
    static List<Order> orders = new ArrayList<>();
    static List<Customer> customers = new ArrayList<>();
    static Map<String, List<Order>> customerOrders = new HashMap<>();

    static void main() {

        initialize(orders, customers, customerOrders);
        printCustomerOrders();

        //Old way
        //mapCustomerOrderOldWay(getNewOrders());

        // New Way
        mapCustomerOrderNewWay(getNewOrders());

        System.out.println();
        System.out.println("Processing......");
        System.out.println();
        printCustomerOrders();
    }

    public static void mapCustomerOrderOldWay(List<Order> newOrders) {
        for (Order ord : newOrders) {
            List<Order> custOrds = customerOrders.get(ord.getCustId());
            if (custOrds == null) {
                custOrds = new ArrayList<>();
                customerOrders.put(ord.getCustId(), custOrds);
            }
            custOrds.add(ord);
        }
    }

    public static void mapCustomerOrderNewWay(List<Order> newOrders) {
        for (Order ord : newOrders) {
            customerOrders.computeIfAbsent(ord.getCustId(), custId -> new ArrayList<Order>()).add(ord);
        }
    }


    public static void initialize(List<Order> orders, List<Customer> customers, Map<String, List<Order>> customerOrders) {
        orders.add(new Order(900, "P204", 14000.50, "C1"));
        orders.add(new Order(901, "P109", 15000.70, "C1"));
        orders.add(new Order(902, "P201", 12000.20, "C1"));
        orders.add(new Order(903, "P301", 21000.00, "C2"));
        orders.add(new Order(904, "P214", 14000.50, "C2"));


        Customer cust1 = new Customer("C1", "Ramesh", "DE");
        Customer cust2 = new Customer("C2", "Rahul", "IN");
        Customer cust3 = new Customer("C3", "Shah", "US");

        List<Order> cust1List = new ArrayList<>();
        cust1List.add(orders.get(0));
        cust1List.add(orders.get(1));
        cust1List.add(orders.get(2));

        customerOrders.put(cust1.getCustId(), cust1List);

        List<Order> cust2List = new ArrayList<>();
        cust2List.add(orders.get(3));
        cust2List.add(orders.get(4));

        customerOrders.put(cust2.getCustId(), cust2List);

        customerOrders.put(cust3.getCustId(), null);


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

    public static void reset() {
        orders = new ArrayList<>();
        customers = new ArrayList<>();
        customerOrders = new HashMap<>();
    }

    static void printCustomerOrders() {
        for (String cId : customerOrders.keySet()) {
            System.out.println();
            System.out.println("Customer Id : " + cId);
            List<Order> ords = customerOrders.get(cId);
            if (ords == null) continue;
            for (Order ord : ords) {
                System.out.print(" ");
                System.out.println(ord);
            }
        }
    }


}