package com.ganesh.practice.dsa.a1_ll;

public class LinkedListGK {

    private Node head;
    private Node tail;
    private int length;

    class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    public LinkedListGK(int value) {
        Node newNode = new Node(value);
        head = newNode;
        tail = newNode;
        length = 1;
    }

    public Node getHead() {
        return head;
    }

    public Node getTail() {
        return tail;
    }

    public int getLength() {
        return length;
    }

    public void printList() {
        Node temp = head;
        System.out.println("Head : "+ head.value);
        while (temp != null) {
            System.out.println(temp.value);
            temp = temp.next;
        }
        System.out.println("Tail : "+ tail.value);

    }

    public void printAll() {
        if (length == 0) {
            System.out.println("Head: null");
            System.out.println("Tail: null");
        } else {
            System.out.println("Head: " + head.value);
            System.out.println("Tail: " + tail.value);
        }
        System.out.println("Length:" + length);
        System.out.println("\nLinked List:");
        if (length == 0) {
            System.out.println("empty");
        } else {
            printList();
        }
    }

    public void makeEmpty() {
        head = null;
        tail = null;
        length = 0;
    }

    public void append(int value) {
        Node newNode = new Node(value);
        if (length == 0) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        length++;
    }

    public Node removeLast() {
        if (length == 0) return null;
        Node temp = head;
        Node pre = head;
        while(temp.next != null) {
            pre = temp;
            temp = temp.next;
        }
        tail = pre;
        tail.next = null;
        length--;
        if (length == 0) {
            head = null;
            tail = null;
        }
        return temp;
    }

    public void prepend(int value) {
        Node newNode = new Node(value);
        if (length == 0) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        length++;
    }

    public Node removeFirst() {
        if (length == 0) return null;
        Node temp = head;
        head = head.next;
        temp.next = null;
        length--;
        if (length == 0) {
            tail = null;
        }
        return temp;
    }

    public Node get(int index) {
        if (index < 0 || index >= length) return null;
        Node temp = head;
        for(int i = 0; i < index; i++) {
            temp = temp.next;
        }
        return temp;
    }

    /// WRITE SET METHOD HERE ///
    //                         //
    //                         //
    //                         //
    //                         //
    /////////////////////////////

    public boolean set(int index, int value){

        if(index>=length) return false;
//        else if (index == 0)  this.prepend(value);
//        else if (index == length) this.append(value) ;
        else{
            Node newNode = new Node(value);
            Node pre = head;

            for(int idx=0; idx<index-1; idx++){
                pre = pre.next;
            }
            Node indexNode = pre.next;



            if (index == 0) {
                head = newNode;
                indexNode = pre;
            }
            if (indexNode == null || indexNode.next ==null)
                tail = newNode;

            if (indexNode != null) {
                newNode.next = indexNode.next;
                indexNode.next = null;
            }
            if(pre != indexNode)
                pre.next = newNode;




            // H        T
            // 0  1  2  3
            // p  nx
            // index 1 value 99



        }

        return true;

    }
}

