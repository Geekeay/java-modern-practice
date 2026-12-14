package com.ganesh.practice.files;

import java.io.IOException;
import java.nio.file.*;

public class FileDeleteJava7 {
    static void main() throws IOException {
        Path file = Path.of("target/classes/data/orders.txt");
        System.out.println("File name "+ file.getFileName());
        System.out.println(" Real path "+file.toRealPath());

        try {

            Files.delete(Path.of("orders_nofile.txt"));
        }
        catch (NoSuchFileException nsfe){
            System.out.println("No Such File Exception Occured");
        }
        catch (DirectoryNotEmptyException dnee){
            System.out.println("Directory Not Empty Exception Occured");
        }
        catch (AccessDeniedException ade){
            System.out.println("Access Denied Exception Occured");
        }
        catch (IOException ioe){
            System.out.println("IO Exception Occured");
        }

        //copyOrMove(file, Path.of("src/main/resources/backup/orders_bkp.txt"));
    }


  public static void copyOrMove(Path src, Path bkp) throws IOException{

        if(Files.exists(bkp)){
            Files.delete(bkp);
            System.out.println("File src/main/resources/backup/orders_bkp.txt deleted");
        }
        Files.copy(src, bkp, StandardCopyOption.COPY_ATTRIBUTES);
        System.out.println("File src/main/resources/backup/orders_bkp.txt created");
    }
}
