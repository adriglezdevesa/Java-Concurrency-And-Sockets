package p9;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Servidor {
    private static final int PUERTO = 5000;
    private static boolean encendido = true;
    private static ServerSocket serverSocket;
    
    // Lista para guardar a los clientes y poder avisarles si el servidor se apaga
    private static final List<PrintWriter> clientesConectados = new ArrayList<>();

    public static void main(String[] args) {
        
        // --- MEJORA 2: Hilo extra para leer la consola del servidor y el comando "apagar" ---
        new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            while (encendido) {
                if (scanner.nextLine().equalsIgnoreCase("apagar")) {
                    apagarServidor();
                }
            }
        }).start();

        try {
            // El ServerSocket se crea UNA SOLA VEZ fuera del bucle
            serverSocket = new ServerSocket(PUERTO);
            System.out.println("Servidor iniciado en el puerto " + PUERTO + ". Escribe 'apagar' para cerrar.");

            while (encendido) {
                try {
                    // El servidor se queda bloqueado aquí esperando clientes
                    Socket clienteSocket = serverSocket.accept();
                    System.out.println("Nuevo cliente conectado: " + clienteSocket.getInetAddress());

                    // --- MEJORA 1: Creamos un hilo por cada cliente para concurrencia ---
                    new Thread(new GestorCliente(clienteSocket)).start();
                    
                } catch (IOException e) {
                    if (!encendido) {
                        System.out.println("El ServerSocket se ha cerrado.");
                    } else {
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- MEJORA 2: Mecanismo de apagado controlado ---
    private static void apagarServidor() {
        encendido = false;
        System.out.println("Apagando servidor... avisando a clientes.");
        
        // Avisamos a todos los clientes activos
        synchronized (clientesConectados) {
            for (PrintWriter out : clientesConectados) {
                out.println("SERVIDOR_APAGANDO: El servidor se va a cerrar.");
            }
        }
        
        try {
            if (serverSocket != null) {
                serverSocket.close(); // Esto rompe el accept() bloqueado
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Clase interna (o externa) para gestionar a cada cliente individualmente
    static class GestorCliente implements Runnable {
        private Socket socket;

        public GestorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                // Añadimos el canal de escritura a la lista global
                synchronized (clientesConectados) {
                    clientesConectados.add(out);
                }

                out.println("Conectado al servidor. Páginas disponibles: 1 (index), 2 (gatos), 3 (perros). Escribe SALIR para salir.");

                String peticion;
                // Leemos lo que nos manda el cliente
                while ((peticion = in.readLine()) != null) {
                    
                    // --- MEJORA 3: El cliente solicita salir explícitamente ---
                    if (peticion.equalsIgnoreCase("SALIR")) {
                        out.println("Desconexión aceptada. ¡Adiós!");
                        break; // Salimos del bucle y el try-with-resources cierra el socket
                    }

                    // Simulamos devolver una página web
                    switch (peticion) {
                        case "1":
                            out.println("<h1>Bienvenido al index.html</h1>");
                            break;
                        case "2":
                            out.println("<h2>Noticia: Los gatos dominarán el mundo</h2>");
                            break;
                        case "3":
                            out.println("<h2>Noticia: Los perros son los mejores amigos</h2>");
                            break;
                        default:
                            out.println("Error 404: Página no encontrada.");
                            break;
                    }
                }
            } catch (IOException e) {
                System.out.println("Conexión con cliente perdida.");
            } finally {
                System.out.println("Cliente desconectado: " + socket.getInetAddress());
                // El socket se cierra automáticamente por el try-with-resources
            }
        }
    }
}