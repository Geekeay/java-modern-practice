package com.ganesh.practice.dsa.a1_ll;

public class LinkedListRevBTW {

    private Node head;
    private int length;

    class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    public LinkedListRevBTW(int value) {
        Node newNode = new Node(value);
        head = newNode;
        length = 1;
    }

    public Node getHead() {
        return head;
    }

    public int getLength() {
        return length;
    }

    public void printList() {
        String output = "";
        Node temp = head;
        while (temp != null) {
            output += temp.value;
            if (temp.next != null) {
                output += " -> ";
            }
            temp = temp.next;
        }
        System.out.println(output.isEmpty() ? "empty list" : output);
    }

    public void makeEmpty() {
        head = null;
        length = 0;
    }

    public void append(int value) {
        Node newNode = new Node(value);
        if (length == 0) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        length++;
    }

    public void reverseBetween(int startIndex, int endIndex) {
        //                ✏️  WRITE YOUR CODE HERE ✏️
        // +=========================================================+
        // | Description:                                            |
        // | - Reverse the nodes from startIndex to endIndex,        |
        // |   including both. Indexes start at 0.                   |
        // | - The nodes before and after that section stay where    |
        // |   they are.                                             |
        // | - startIndex equal to endIndex: nothing changes.        |
        // | - Empty list or one node: nothing changes.              |
        // | - Move the nodes. Don't change any values. Update head. |
        // |                                                         |
        // | Steps:                                                  |
        // | 1. Write your code below this box.                      |
        // | 2. Click Run tests.                                     |
        // | 3. To see what Main.java printed, click                 |
        // |    testMainRuns, then User logs. Compare it to          |
        // |    EXPECTED OUTPUT at the bottom of Main.java.          |
        // +=========================================================+


    }

}
