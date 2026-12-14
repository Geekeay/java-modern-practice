package com.ganesh.practice.dsa.a1_ll;


public class MainLLRevBTW {

    public static void main(String[] args) {

        // 1 -> 2 -> 3 -> 4 -> 5,  reverse indexes 2 to 4
        LinkedListRevBTW myLinkedList = new LinkedListRevBTW(1);
        myLinkedList.append(2);
        myLinkedList.append(3);
        myLinkedList.append(4);
        myLinkedList.append(5);

        myLinkedList.reverseBetween(2, 4);
        myLinkedList.printList();

        // 1 -> 2 -> 3 -> 4 -> 5,  reverse indexes 0 to 2   (the head changes)
        myLinkedList = new LinkedListRevBTW(1);
        myLinkedList.append(2);
        myLinkedList.append(3);
        myLinkedList.append(4);
        myLinkedList.append(5);

        myLinkedList.reverseBetween(0, 2);
        myLinkedList.printList();


        /*
            EXPECTED OUTPUT:
            ----------------
            1 -> 2 -> 5 -> 4 -> 3
            3 -> 2 -> 1 -> 4 -> 5

        */

    }

}
