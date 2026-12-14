package com.doj0.repository.file;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

public class FileRepository {

    protected void initializeFile(
        Path path, 
        String fileHeader,
        String entityName
    ) {
        try {
            Files.createDirectories(path.getParent());

            if (Files.notExists(path)) {
                try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
                )) {
                    writer.write(fileHeader);
                    writer.newLine();
                }
            } 

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to initialize " + entityName 
                + " file",
                e
            );
        }

    }

    protected void moveTempToMain(
        Path temp,
        Path main
    ) throws IOException {
        try {
            try {
                Files.move(
                    temp, 
                    main, 
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temp, 
                    main, 
                    StandardCopyOption.REPLACE_EXISTING
                );
            }  
        } catch (IOException e) {
            throw e;
        }
    }
}
