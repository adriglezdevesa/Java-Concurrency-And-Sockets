package p10;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private static final int PUERTO = 5000;
    private static final String HOST = "localhost";
    
    // --- MEJORA 3: Variables para la reconexión automática ---
    private static final int MAX_INTENTOS = 5;
    private static final int TIEMPO_ESPERA_MS = 3000; 

    public static void main(String[] args) {
        int intentos = 0;
        boolean conectado = false;

        // Bucle externo para gestionar las reconexiones
        while (intentos < MAX_INTENTOS && !conectado) {
            try {
                System.out.println("Intentando conectar al servidor... (Intento " + (intentos + 1) + ")");
                
                Socket socket = new Socket(HOST, PUERTO);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in);

                // Leemos el mensaje del servidor ("ERROR: Lleno" o "Por favor, introduce tu nombre...")
                String mensajeBienvenida = in.readLine();
                if (mensajeBienvenida != null && mensajeBienvenida.startsWith("ERROR")) {
                    System.out.println(mensajeBienvenida);
                    socket.close();
                    return; // Si estamos rechazados por aforo, cerramos el programa
                }

                System.out.println(mensajeBienvenida);
                String nombre = scanner.nextLine(); // Escribimos nuestro nombre
                out.println(nombre); // Se lo mandamos al server (Mejora 1)
                
                conectado = true;
                intentos = 0; // Reseteamos intentos si conectamos bien

                // Hilo secundario del cliente EXCLUSIVO para leer mensajes del servidor
                Thread hiloLectura = new Thread(() -> {
                    try {
                        String mensajeServidor;
                        while ((mensajeServidor = in.readLine()) != null) {
                            System.out.println(mensajeServidor);
                        }
                    } catch (IOException e) {
                        System.out.println("\n[Se ha perdido la conexión con el servidor]");
                    }
                });
                hiloLectura.start();

                // Hilo principal usado para enviar nuestros mensajes
                while (true) {
                    String miMensaje = scanner.nextLine();
                    out.println(miMensaje);
                    
                    // Si el hilo de lectura muere porque el socket se cerró, salimos de este bucle
                    if (!hiloLectura.isAlive()) {
                        break; 
                    }
                }

            } catch (IOException e) {
                conectado = false;
                intentos++;
                System.out.println("Fallo al conectar. Reintentando en " + (TIEMPO_ESPERA_MS/1000) + " segundos...");
                try {
                    Thread.sleep(TIEMPO_ESPERA_MS); // Esperamos antes de reintentar (Mejora 3)
                } catch (InterruptedException ie) {
                    ie.printStackTrace();
                }
            }
        }

        if (!conectado) {
            System.out.println("Se superó el número máximo de intentos. Cerrando cliente.");
        }
    }
}