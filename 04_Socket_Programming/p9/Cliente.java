package p9;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    public static void main(String[] args) {
        final int PUERTO = 5000;
        final String HOST = "localhost";

        try (
            Socket socket = new Socket(HOST, PUERTO);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            Scanner scanner = new Scanner(System.in)
        ) {
            // Leemos el mensaje de bienvenida del servidor
            System.out.println("Servidor: " + in.readLine());

            while (true) {
                System.out.print("Introduce una opción (o SALIR): ");
                String opcion = scanner.nextLine();

                out.println(opcion); // Enviamos petición

                // --- MEJORA 3: Salida controlada ---
                if (opcion.equalsIgnoreCase("SALIR")) {
                    System.out.println("Servidor: " + in.readLine()); // Leemos el "Adiós"
                    break;
                }

                // Leemos la respuesta ("la página web")
                String respuesta = in.readLine();
                
                // --- MEJORA 2: Detectamos si el servidor nos avisa de que se apaga ---
                if (respuesta == null || respuesta.startsWith("SERVIDOR_APAGANDO")) {
                    System.out.println("\n[ALERTA] " + respuesta);
                    break;
                }

                System.out.println("\n--- CONTENIDO ---");
                System.out.println(respuesta);
                System.out.println("-----------------\n");
            }

        } catch (IOException ex) {
            System.out.println("No se pudo conectar al servidor o la conexión se cayó.");
        }
    }
}