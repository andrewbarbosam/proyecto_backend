package org.breaze;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * Registro de eventos en logs.txt
 */
public class GestorLogs {
    private static final Path LOGS = Path.of("logs.txt");

    public static void escribir(String mensaje) {
        String linea = "[" + LocalDateTime.now() + "] " + mensaje;
        System.out.println(linea);
        try {
            Files.writeString(LOGS, linea + System.lineSeparator(), StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
