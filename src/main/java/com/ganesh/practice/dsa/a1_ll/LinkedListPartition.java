package com.ganesh.practice.dsa.a1_ll;

import java.util.Objects;


public class LinkedListPartition {

    private Node head;
    private int length;

    class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj){
            if(this == obj) return true;
            if(!(obj instanceof Node n)) return false;

            return Objects.equals(this.value, n.value);
        }
        @Override
        public int hashCode(){
            return Objects.hash(this.value);
        }

        int getValue(){
            return value;
        }
        @Override
        public String toString(){
            return String.valueOf(this.value);
        }

    }

    public LinkedListPartition(int value) {

        head =  new Node(value);
        length = 1;
    }

    public Node getHead() {
        return head;
    }

    public int getLength() {
        return length;
    }

    public void printList() {
        Node temp = head;
        if (temp == null) {
            System.out.println("empty");
        } else {
            while (temp != null) {
                System.out.print(temp.value);
                temp = temp.next;
                if (temp != null) {
                    System.out.print(" -> ");
                }
            }
            System.out.println();
        }
    }

    public void makeEmpty() {
        head = null;
        length = 0;
    }

    public void append(int value) {
        Node newNode = new Node(value);
        if (head == null) {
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

    // WRITE THE PARTITIONLIST METHOD HERE //
    //                                     //
    //                                     //
    //                                     //
    //                                     //
    /////////////////////////////////////////

    public void partitionList(int valueTh){
        System.out.println("Partition value Less than or equal to "+valueTh);
        if(head == null || head.next == null) return;

        //Comparator byFieldValue = Comparator.comparingInt(Node::value);
        Node d1 = null;
        Node pre1 = null;

        Node d2 = head;
        Node pre2 = null;
        Node secHead = null;
        // check for 1 node
        while (d2 != null){
            if (Integer.compare(d2.getValue(), valueTh) < 0){
                pre1 = d1;
                if(d1 == null) {
                    d1 = d2;
                    head = d2;
                }
                else {
                    d1.next = d2;
                    d1 = d2;
                }
                if(pre2 != null)
                    pre2.next = d2.next;

                d2 = d2.next;
                d1.next = null;
                //System.out.println("Inside Match");
            }else{
                if(secHead == null) secHead = d2;
                pre2 = d2;
                d2 = d2.next;
            }

        }
        if(d1 != null)
            d1.next = secHead;
    }

}

