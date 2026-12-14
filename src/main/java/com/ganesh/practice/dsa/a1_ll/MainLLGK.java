package com.ganesh.practice.dsa.a1_ll;

public class MainLLGK {

    public static void main(String[] args) {

        LinkedListGK myLinkedList = new LinkedListGK(0);
        myLinkedList.append(1);
//        myLinkedList.append(2);
//        myLinkedList.append(3);

        System.out.println("Linked List before set():");
        myLinkedList.printList();

        myLinkedList.set(0, 99);

        System.out.println("\nLinked List after set():");
        myLinkedList.printList();


        /*
            EXPECTED OUTPUT:
            ----------------
            Linked List before set():
            0
            1
            2
            3

            Linked List after set():
            0
            1
            99
            3

        */

    }

}