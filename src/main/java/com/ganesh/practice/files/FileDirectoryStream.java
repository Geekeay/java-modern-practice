package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;

public class FileDirectoryStream {
    static void main() throws IOException {
        DirectoryStream<Path> dStream = Files.newDirectoryStream(Path.of("src/main/resources/data"), "*.txt");
        for(Path file: dStream){
            //System.out.println(Files.readAttributes(file, BasicFileAttributes.class).fileKey());

            System.out.println(file.getFileName());
        }
    }
}
