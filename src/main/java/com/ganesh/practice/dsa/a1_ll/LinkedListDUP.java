package com.ganesh.practice.dsa.a1_ll;

import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

public class LinkedListDUP {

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
            if(!(obj instanceof Node otherNodeObj)) return false;
            return Objects.equals(this.value, otherNodeObj.value);
        }
        @Override
        public int hashCode(){
            return Objects.hashCode(this.value);
        }

    }

    public LinkedListDUP(int value) {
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
        Node temp = head;
        while (temp != null) {
            System.out.println(temp.value);
            temp = temp.next;
        }
    }

    public void printAll() {
        if (length == 0) {
            System.out.println("Head: null");
        } else {
            System.out.println("Head: " + head.value);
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

    // WRITE THE REMOVEDUPLICATES METHOD HERE //
    //                                        //
    //                                        //
    //                                        //
    //                                        //
    ////////////////////////////////////////////
    public void removeDuplicates(){
        if(head == null) return;
        Set<Node> nodeSet = null;
        Node temp = head;
        Node prev = null;
        while(temp != null){
            System.out.println(temp);
            if(nodeSet == null){
                nodeSet = new HashSet<>();
                nodeSet.add(temp);
            }
            else if(nodeSet.contains(temp)){
                this.removeLocal(temp, prev);
                temp = prev;
                length--;
            }else{
                nodeSet.add(temp);
            }
            prev = temp;
            temp = temp.next;
        }

    }

    public void removeDuplicatesClaude() {
        Set<Integer> seen = new HashSet<>();
        Node current = head;
        Node prev = null;

        while (current != null) {
            if (seen.add(current.value)) {
                // first time we see this value: keep the node
                prev = current;
            } else {
                // duplicate: unlink it
                prev.next = current.next;
                length--;
            }
            current = current.next;   // still valid, since we didn't null it
        }
    }

    public void removeLocal(Node n, Node prevNode){
        prevNode.next = n.next;
        n.next = null;

    }

}

