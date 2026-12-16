package com.ganesh.practice.misc;

import java.io.*;

public class FlushDemo {
    public static void main(String[] args) throws Exception {
        // a buffered console writer WITHOUT auto-flush
        PrintWriter out = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(System.out)));

        for (String w : "The order failed because port NE-4012 was busy. Support should retry tomorrow.".split(" ")) {
            out.print(w + " ");
            out.flush();        // run once with this line, once without
            Thread.sleep(400);
        }
        out.println();
        out.flush();            // without this the text can be lost
    }
}