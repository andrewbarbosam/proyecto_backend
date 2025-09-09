package org.breaze;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/**
 * Utilidades para leer archivos FASTA y calcular MD5 (JDK 11).
 */
public class UtilidadesFasta {

    public static String leerSecuencia(Path rutaFasta) throws IOException {
        if (!Files.exists(rutaFasta)) throw new IOException("Archivo FASTA no encontrado: " + rutaFasta);
        StringBuilder sb = new StringBuilder();
        for (String linea : Files.readAllLines(rutaFasta, StandardCharsets.UTF_8)) {
            linea = linea.trim();
            if (linea.isEmpty()) continue;
            if (linea.startsWith(">")) continue;
            sb.append(linea);
        }
        return sb.toString().toUpperCase();
    }

    public static String md5Hex(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hx = Integer.toHexString(0xff & b);
                if (hx.length() == 1) sb.append('0');
                sb.append(hx);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
