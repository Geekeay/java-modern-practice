package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileReadAll {

    static void main() throws IOException {
        Path file = Path.of("src/main/resources/data/orders.txt");
        if(Files.exists(file)){
            System.out.println(Files.readString(file));
        }
    }
}
