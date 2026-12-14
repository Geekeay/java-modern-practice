package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.*;

// Control+C to stop in MAC OS

public class FileWatchService {
    static void main() throws IOException,InterruptedException {
        WatchService watcher = FileSystems.getDefault().newWatchService();
        Path directory = Path.of("src/main/resources/backup");
        directory.register(watcher, StandardWatchEventKinds.ENTRY_CREATE);

        while(true){
            WatchKey key = watcher.take();
            for(WatchEvent<?> event: key.pollEvents()){
                Path name = (Path)event.context();
                System.out.println(name.getFileName());
            }
            key.reset();
        }
    }
}
