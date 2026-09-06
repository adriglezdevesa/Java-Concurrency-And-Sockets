package p10;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final int PUERTO = 5000;
    
    // --- MEJORA 2: Límite de clientes ---
    private static final int MAX_CLIENTES = 3; 
    
    // Usamos CopyOnWriteArrayList porque es Thread-Safe (varios hilos la leen/escriben sin petar)
    private static final CopyOnWriteArrayList<PrintWriter> escritores = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        System.out.println("Servidor de Chat iniciado...");

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            while (true) {
                Socket clienteSocket = serverSocket.accept();
                
                // --- MEJORA 2: Rechazar conexión si estamos llenos ---
                if (escritores.size() >= MAX_CLIENTES) {
                    PrintWriter rechazo = new PrintWriter(clienteSocket.getOutputStream(), true);
                    rechazo.println("ERROR: Servidor lleno. No se admiten más clientes.");
                    clienteSocket.close();
                    System.out.println("Se rechazó una conexión (Aforo completo).");
                    continue; // Saltamos a la siguiente iteración del while
                }

                System.out.println("Nuevo cliente conectado desde: " + clienteSocket.getInetAddress());
                
                // Hilo independiente para gestionar este cliente
                new Thread(new ManejadorCliente(clienteSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Clase encargada de manejar a un cliente específico
    private static class ManejadorCliente implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String nombreUsuario; // --- MEJORA 1: Identificador ---

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                
                // Pedimos el nombre al cliente nada más entrar
                out.println("Por favor, introduce tu nombre de usuario:");
                nombreUsuario = in.readLine();
                
                // Si se desconecta justo al poner el nombre
                if (nombreUsuario == null) {
                    return; 
                }

                escritores.add(out);
                difundirMensaje("Servidor: " + nombreUsuario + " se ha unido al chat.");

                String mensaje;
                // Bucle escuchando los mensajes que manda ESTE cliente
                while ((mensaje = in.readLine()) != null) {
                    // --- MEJORA 1: Añadimos el nombre del emisor a cada mensaje ---
                    difundirMensaje("[" + nombreUsuario + "]: " + mensaje);
                }

            } catch (IOException e) {
                System.out.println("Error con el cliente " + nombreUsuario);
            } finally {
                // Cuando el cliente se va (rompe el bucle), lo limpiamos todo
                if (out != null) {
                    escritores.remove(out);
                }
                if (nombreUsuario != null) {
                    difundirMensaje("Servidor: " + nombreUsuario + " ha abandonado el chat.");
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        // Método para reenviar el mensaje a TODOS los clientes conectados
        private void difundirMensaje(String mensaje) {
            System.out.println("Broadcast: " + mensaje); // Para verlo también en la consola del server
            for (PrintWriter escritor : escritores) {
                escritor.println(mensaje);
            }
        }
    }
}