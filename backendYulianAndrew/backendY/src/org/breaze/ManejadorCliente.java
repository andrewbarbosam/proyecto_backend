package org.breaze;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Manejador de cliente que entiende comandos CRUD y DETECTAR.
 *
 * Protocol simple (línea por línea):
 * - LIST PACIENTES
 * - GET PACIENTE <id>
 * - CREATE PACIENTE <linea_csv>   (ej: CREATE PACIENTE P003,Nombre,30,M,pacientes_fasta/P003.fasta)
 * - UPDATE PACIENTE <id> <linea_csv>
 * - DELETE PACIENTE <id>
 *
 * - LIST ENFERMEDADES
 * - GET ENFERMEDAD <id>
 * - CREATE ENFERMEDAD <linea_csv>
 * - UPDATE ENFERMEDAD <id> <linea_csv>
 * - DELETE ENFERMEDAD <id>
 *
 * - DETECTAR <idPaciente> <idEnfermedad>
 * - QUIT
 */
public class ManejadorCliente implements Runnable {
    private final Socket cliente;
    private final int idCliente;

    public ManejadorCliente(Socket cliente, int idCliente) {
        this.cliente = cliente;
        this.idCliente = idCliente;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)) {

            out.println("SERVIDOR: Hola, cliente #" + idCliente + ". Envie comandos (QUIT para salir).");
            GestorCSV.inicializarArchivos();

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.equalsIgnoreCase("QUIT")) {
                    out.println("BYE");
                    break;
                } else if (line.equalsIgnoreCase("LIST PACIENTES")) {
                    for (String p : GestorCSV.listarPacientes()) out.println(p);
                    out.println("END");
                } else if (line.startsWith("GET PACIENTE ")) {
                    String id = line.substring("GET PACIENTE ".length()).trim();
                    String r = GestorCSV.obtenerPaciente(id);
                    out.println(r == null ? "NOT_FOUND" : r);
                } else if (line.startsWith("CREATE PACIENTE ")) {
                    String csv = line.substring("CREATE PACIENTE ".length()).trim();
                    boolean ok = GestorCSV.crearPaciente(csv);
                    out.println(ok ? "CREATED" : "ALREADY_EXISTS");
                } else if (line.startsWith("UPDATE PACIENTE ")) {
                    String rest = line.substring("UPDATE PACIENTE ".length()).trim();
                    int sp = rest.indexOf(' ');
                    if (sp < 0) { out.println("ERROR"); continue; }
                    String id = rest.substring(0, sp);
                    String csv = rest.substring(sp+1);
                    boolean ok = GestorCSV.actualizarPaciente(id, csv);
                    out.println(ok ? "UPDATED" : "NOT_FOUND");
                } else if (line.startsWith("DELETE PACIENTE ")) {
                    String id = line.substring("DELETE PACIENTE ".length()).trim();
                    boolean ok = GestorCSV.eliminarPaciente(id);
                    out.println(ok ? "DELETED" : "NOT_FOUND");
                } else if (line.equalsIgnoreCase("LIST ENFERMEDADES")) {
                    for (String p : GestorCSV.listarEnfermedades()) out.println(p);
                    out.println("END");
                } else if (line.startsWith("GET ENFERMEDAD ")) {
                    String id = line.substring("GET ENFERMEDAD ".length()).trim();
                    String r = GestorCSV.obtenerEnfermedad(id);
                    out.println(r == null ? "NOT_FOUND" : r);
                } else if (line.startsWith("CREATE ENFERMEDAD ")) {
                    String csv = line.substring("CREATE ENFERMEDAD ".length()).trim();
                    boolean ok = GestorCSV.crearEnfermedad(csv);
                    out.println(ok ? "CREATED" : "ALREADY_EXISTS");
                } else if (line.startsWith("UPDATE ENFERMEDAD ")) {
                    String rest = line.substring("UPDATE ENFERMEDAD ".length()).trim();
                    int sp = rest.indexOf(' ');
                    if (sp < 0) { out.println("ERROR"); continue; }
                    String id = rest.substring(0, sp);
                    String csv = rest.substring(sp+1);
                    boolean ok = GestorCSV.actualizarEnfermedad(id, csv);
                    out.println(ok ? "UPDATED" : "NOT_FOUND");
                } else if (line.startsWith("DELETE ENFERMEDAD ")) {
                    String id = line.substring("DELETE ENFERMEDAD ".length()).trim();
                    boolean ok = GestorCSV.eliminarEnfermedad(id);
                    out.println(ok ? "DELETED" : "NOT_FOUND");
                } else if (line.startsWith("DETECTAR ")) {
                    String rest = line.substring("DETECTAR ".length()).trim();
                    String[] parts = rest.split("\\s+");
                    if (parts.length < 2) { out.println("ERROR"); continue; }
                    String idPaciente = parts[0];
                    String idEnfermedad = parts[1];

                    String pacienteLine = GestorCSV.obtenerPaciente(idPaciente);
                    String enfermedadLine = GestorCSV.obtenerEnfermedad(idEnfermedad);
                    if (pacienteLine == null || enfermedadLine == null) {
                        out.println("NOT_FOUND");
                        continue;
                    }
                    String[] pparts = pacienteLine.split(",",5);
                    String[] eparts = enfermedadLine.split(",",4);
                    String rutaPaciente = pparts[4];
                    String archivoEnf = eparts[3];

                    try {
                        String seqPaciente = UtilidadesFasta.leerSecuencia(Path.of(rutaPaciente));
                        String seqEnf = UtilidadesFasta.leerSecuencia(Path.of("data/enfermedades").resolve(archivoEnf));
                        String md5Paciente = UtilidadesFasta.md5Hex(seqPaciente);
                        String md5Enf = UtilidadesFasta.md5Hex(seqEnf);
                        boolean contiene = seqPaciente.contains(seqEnf);
                        String resultado = contiene ? "POSITIVO" : "NEGATIVO";
                        String lineaDet = idPaciente + "," + idEnfermedad + "," + resultado + "," + LocalDate.now();
                        GestorCSV.registrarDeteccion(lineaDet);
                        out.println("RESULT " + resultado + " MD5_PACIENTE:" + md5Paciente + " MD5_ENF:" + md5Enf);
                    } catch (Exception ex) {
                        out.println("ERROR_LEYENDO_FASTA " + ex.getMessage());
                    }
                } else {
                    out.println("UNKNOWN_COMMAND");
                }
            }

        } catch (Exception e) {
            GestorLogs.escribir("Error con cliente #" + idCliente + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { cliente.close(); } catch (Exception ignore) {}
            GestorLogs.escribir("Cliente #" + idCliente + " desconectado.");
        }
    }
}
