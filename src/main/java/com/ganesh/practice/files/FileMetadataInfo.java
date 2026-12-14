package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

public class FileMetadataInfo {
    static void main() throws IOException {
        Path file = Path.of("src/main/resources/data/orders.txt");
        System.out.println("Owner :"+ Files.getOwner(file));
        System.out.println("PosixFilePermissions :"+Files.getPosixFilePermissions(file));
        System.out.println("LastModifiedTime :"+Files.getLastModifiedTime(file));

        BasicFileAttributes bFAClass = Files.readAttributes(file, BasicFileAttributes.class);
        System.out.println("Creation Time : "+bFAClass.creationTime());
        System.out.println("is Symbolic Link? : "+bFAClass.isSymbolicLink());

    }
}
