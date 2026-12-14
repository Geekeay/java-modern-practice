package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileReadLines {
    static void main() throws IOException {
        Path file = Path.of("src/main/resources/data/orders.txt");
        if(Files.exists(file)){
            List<String> orderList = Files.readAllLines(file);
            System.out.println("Read Lines start \n");
            for(String line:orderList){
                System.out.println(line);
            }
            System.out.println();
            System.out.println("Read Lines End");

        }

    }
}
