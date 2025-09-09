package tcp_server;

import org.breaze.GestorLogs;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor TCP simple (JDK 11 compatible) que atiende operaciones CRUD y detecciones (MD5 + búsqueda de subcadena).
 * Comunicación por texto plano: el cliente envía comandos y el servidor responde con líneas de texto.
 *
 * Puerto por defecto: 5000
 */
public class TCPServer {
    private final int puerto;
    private int contadorClientes = 0;

    public TCPServer(int puerto) {
        this.puerto = puerto;
    }

    public void iniciar() {
        try (ServerSocket serverSocket = new ServerSocket(puerto)) {
            GestorLogs.escribir("Servidor iniciado en puerto: " + puerto);
            System.out.println("Servidor TCP iniciado en puerto: " + puerto);

            while (true) {
                Socket cliente = serverSocket.accept();
                contadorClientes++;
                GestorLogs.escribir("Cliente #" + contadorClientes + " conectado desde " + cliente.getRemoteSocketAddress());
                org.breaze.ManejadorCliente manejador = new org.breaze.ManejadorCliente(cliente, contadorClientes);
                Thread hilo = new Thread(manejador);
                hilo.start();
            }
        } catch (Exception e) {
            GestorLogs.escribir("Error crítico del servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        TCPServer servidor = new TCPServer(5000);
        servidor.iniciar();
    }
}
