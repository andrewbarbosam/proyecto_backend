package org.breaze;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestor simple de CSV (archivos planos) con operaciones CRUD básicas sobre 'pacientes.txt' y 'enfermedades.txt'.
 * Compatible con JDK 11.
 */
public class GestorCSV {
    private static final Path PACIENTES = Path.of("pacientes.txt");
    private static final Path ENFERMEDADES = Path.of("enfermedades.txt");
    private static final Path DETECCIONES = Path.of("detecciones.txt");

    public static void inicializarArchivos() throws IOException {
        crearSiNoExiste(PACIENTES, "id,nombre,edad,genero,archivo_genoma\n");
        crearSiNoExiste(ENFERMEDADES, "id,nombre,descripcion,archivo_genoma\n");
        crearSiNoExiste(DETECCIONES, "id_paciente,id_enfermedad,resultado,fecha\n");
    }

    private static void crearSiNoExiste(Path p, String cabecera) throws IOException {
        if (!Files.exists(p)) {
            Files.write(p, cabecera.getBytes(StandardCharsets.UTF_8));
        }
    }

    // Lectura completa (sin la cabecera)
    private static List<String> leerLineasSinCabecera(Path p) throws IOException {
        List<String> todas = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String linea = br.readLine(); // cabecera
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    todas.add(linea);
                }
            }
        }
        return todas;
    }

    // ========== PACIENTES CRUD ==========
    public static List<String> listarPacientes() throws IOException {
        return leerLineasSinCabecera(PACIENTES);
    }

    public static String obtenerPaciente(String id) throws IOException {
        for (String linea : listarPacientes()) {
            String[] partes = linea.split(",", 5);
            if (partes.length > 0 && partes[0].equals(id)) return linea;
        }
        return null;
    }

    public static boolean crearPaciente(String linea) throws IOException {
        String[] partes = linea.split(",", 5);
        if (partes.length < 5) throw new IllegalArgumentException("Formato paciente inválido, se requieren 5 campos.");
        String id = partes[0];
        if (obtenerPaciente(id) != null) return false; // ya existe
        try (BufferedWriter bw = Files.newBufferedWriter(PACIENTES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            bw.write(linea);
            bw.newLine();
        }
        return true;
    }

    public static boolean actualizarPaciente(String id, String nuevaLinea) throws IOException {
        List<String> lineas = listarPacientes();
        boolean encontrado = false;
        for (int i = 0; i < lineas.size(); i++) {
            String[] partes = lineas.get(i).split(",", 5);
            if (partes.length > 0 && partes[0].equals(id)) {
                lineas.set(i, nuevaLinea);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) return false;
        // Reescribir archivo con cabecera
        Files.writeString(PACIENTES, "id,nombre,edad,genero,archivo_genoma\n", StandardCharsets.UTF_8);
        try (BufferedWriter bw = Files.newBufferedWriter(PACIENTES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
        return true;
    }

    public static boolean eliminarPaciente(String id) throws IOException {
        List<String> lineas = listarPacientes();
        boolean eliminado = lineas.removeIf(l -> l.split(",",5)[0].equals(id));
        if (!eliminado) return false;
        Files.writeString(PACIENTES, "id,nombre,edad,genero,archivo_genoma\n", StandardCharsets.UTF_8);
        try (BufferedWriter bw = Files.newBufferedWriter(PACIENTES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
        return true;
    }

    // ========== ENFERMEDADES CRUD ==========
    public static List<String> listarEnfermedades() throws IOException {
        return leerLineasSinCabecera(ENFERMEDADES);
    }

    public static String obtenerEnfermedad(String id) throws IOException {
        for (String linea : listarEnfermedades()) {
            String[] partes = linea.split(",", 4);
            if (partes.length > 0 && partes[0].equals(id)) return linea;
        }
        return null;
    }

    public static boolean crearEnfermedad(String linea) throws IOException {
        String[] partes = linea.split(",", 4);
        if (partes.length < 4) throw new IllegalArgumentException("Formato enfermedad inválido, se requieren 4 campos.");
        String id = partes[0];
        if (obtenerEnfermedad(id) != null) return false; // ya existe
        try (BufferedWriter bw = Files.newBufferedWriter(ENFERMEDADES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            bw.write(linea);
            bw.newLine();
        }
        return true;
    }

    public static boolean actualizarEnfermedad(String id, String nuevaLinea) throws IOException {
        List<String> lineas = listarEnfermedades();
        boolean encontrado = false;
        for (int i = 0; i < lineas.size(); i++) {
            String[] partes = lineas.get(i).split(",", 4);
            if (partes.length > 0 && partes[0].equals(id)) {
                lineas.set(i, nuevaLinea);
                encontrado = true;
                break;
            }
        }
        if (!encontrado) return false;
        Files.writeString(ENFERMEDADES, "id,nombre,descripcion,archivo_genoma\n", StandardCharsets.UTF_8);
        try (BufferedWriter bw = Files.newBufferedWriter(ENFERMEDADES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
        return true;
    }

    public static boolean eliminarEnfermedad(String id) throws IOException {
        List<String> lineas = listarEnfermedades();
        boolean eliminado = lineas.removeIf(l -> l.split(",",4)[0].equals(id));
        if (!eliminado) return false;
        Files.writeString(ENFERMEDADES, "id,nombre,descripcion,archivo_genoma\n", StandardCharsets.UTF_8);
        try (BufferedWriter bw = Files.newBufferedWriter(ENFERMEDADES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            for (String l : lineas) {
                bw.write(l);
                bw.newLine();
            }
        }
        return true;
    }

    // Detecciones (append)
    public static void registrarDeteccion(String linea) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(DETECCIONES, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            bw.write(linea);
            bw.newLine();
        }
    }
}
