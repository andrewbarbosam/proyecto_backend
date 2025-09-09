package org.breaze;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Cliente TCP interactivo que permite gestionar CRUD de pacientes/enfermedades
 * y ejecutar detecciones. Corre en la terminal y se comunica con TCPServer.
 */
public class ClientTCP {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 5000;

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            // Mensaje inicial
            System.out.println("SERVIDOR> " + in.readLine());

            boolean salir = false;
            while (!salir) {
                System.out.println("\n=== MENU CLIENTE ===");
                System.out.println("1. Listar pacientes");
                System.out.println("2. Crear paciente");
                System.out.println("3. Actualizar paciente");
                System.out.println("4. Eliminar paciente");
                System.out.println("5. Listar enfermedades");
                System.out.println("6. Crear enfermedad");
                System.out.println("7. Detectar enfermedad en paciente");
                System.out.println("8. Salir");
                System.out.print("Seleccione una opción: ");
                int opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1:
                        out.println("LIST PACIENTES");
                        mostrarRespuesta(in);
                        break;
                    case 2:
                        System.out.print("ID: ");
                        String idP = sc.nextLine();
                        System.out.print("Nombre: ");
                        String nombreP = sc.nextLine();
                        System.out.print("Edad: ");
                        String edadP = sc.nextLine();
                        System.out.print("Género (M/F): ");
                        String generoP = sc.nextLine();
                        System.out.print("Archivo genoma: ");
                        String archivoP = sc.nextLine();
                        String lineaP = idP + "," + nombreP + "," + edadP + "," + generoP + "," + archivoP;
                        out.println("CREATE PACIENTE " + lineaP);
                        System.out.println("SERVIDOR> " + in.readLine());
                        break;
                    case 3:
                        System.out.print("ID del paciente: ");
                        String idU = sc.nextLine();
                        System.out.print("Nueva línea CSV: ");
                        String nuevaP = sc.nextLine();
                        out.println("UPDATE PACIENTE " + idU + " " + nuevaP);
                        System.out.println("SERVIDOR> " + in.readLine());
                        break;
                    case 4:
                        System.out.print("ID del paciente: ");
                        String idD = sc.nextLine();
                        out.println("DELETE PACIENTE " + idD);
                        System.out.println("SERVIDOR> " + in.readLine());
                        break;
                    case 5:
                        out.println("LIST ENFERMEDADES");
                        mostrarRespuesta(in);
                        break;
                    case 6:
                        System.out.print("ID: ");
                        String idE = sc.nextLine();
                        System.out.print("Nombre: ");
                        String nombreE = sc.nextLine();
                        System.out.print("Descripción: ");
                        String descE = sc.nextLine();
                        System.out.print("Archivo genoma: ");
                        String archivoE = sc.nextLine();
                        String lineaE = idE + "," + nombreE + "," + descE + "," + archivoE;
                        out.println("CREATE ENFERMEDAD " + lineaE);
                        System.out.println("SERVIDOR> " + in.readLine());
                        break;
                    case 7:
                        System.out.print("ID paciente: ");
                        String idPac = sc.nextLine();
                        System.out.print("ID enfermedad: ");
                        String idEnf = sc.nextLine();
                        out.println("DETECTAR " + idPac + " " + idEnf);
                        System.out.println("SERVIDOR> " + in.readLine());
                        break;
                    case 8:
                        out.println("QUIT");
                        System.out.println("SERVIDOR> " + in.readLine());
                        salir = true;
                        break;
                    default:
                        System.out.println("Opción inválida");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void mostrarRespuesta(BufferedReader in) throws Exception {
        String linea;
        while ((linea = in.readLine()) != null) {
            if ("END".equals(linea)) break;
            System.out.println("SERVIDOR> " + linea);
        }
    }
}
