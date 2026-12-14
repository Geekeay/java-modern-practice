package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileCopyMove {
    static void main() throws IOException {
        Path srcFile = Path.of("src/main/resources/data/orders.txt");
        Path targetFile = Path.of("src/main/resources/data/orders_bkp.txt");
        if(Files.exists(targetFile)) Files.delete(targetFile);
        Files.copy(srcFile, targetFile, StandardCopyOption.COPY_ATTRIBUTES);

        Path targetFile1 = Path.of("src/main/resources/backup/orders_bkp.txt");
        Files.move(targetFile, targetFile1, StandardCopyOption.REPLACE_EXISTING);
    }
}
