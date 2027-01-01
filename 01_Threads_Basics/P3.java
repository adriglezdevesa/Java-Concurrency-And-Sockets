import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Pasa una imagen a escala de grises repartiendo las filas entre varios hilos.
 * Uso: java P3 <numero_de_hilos> <imagen>
 */
public class P3 {

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: java P3 <numero_de_hilos> <imagen>");
            return;
        }
        int numThreads = Integer.parseInt(args[0]);
        if (numThreads < 1) {
            System.out.println("El número de hilos debe ser al menos 1");
            return;
        }

        try {
            BufferedImage original = ImageIO.read(new File(args[1]));
            if (original == null) {
                System.out.println("El fichero no es una imagen válida");
                return;
            }
            BufferedImage resultado = new BufferedImage(
                    original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_ARGB);

            BiWorker[] workers = new BiWorker[numThreads];
            for (int i = 0; i < numThreads; i++) {
                workers[i] = new BiWorker(i, numThreads, original, resultado);
                workers[i].start();
            }

            // Hay que esperar a todos los hilos antes de guardar la imagen
            for (BiWorker worker : workers) {
                worker.join();
            }

            ImageIO.write(resultado, "png", new File("result.png"));
            System.out.println("Imagen guardada en result.png");
        } catch (IOException ex) {
            System.out.println("Error al leer o escribir la imagen: " + ex.getMessage());
        } catch (InterruptedException ex) {
            System.out.println("Ejecución interrumpida");
        }
    }
}

class BiWorker extends Thread {

    private final int id;
    private final int numThreads;
    private final BufferedImage original;
    private final BufferedImage resultado;

    BiWorker(int id, int numThreads, BufferedImage original, BufferedImage resultado) {
        this.id = id;
        this.numThreads = numThreads;
        this.original = original;
        this.resultado = resultado;
    }

    @Override
    public void run() {
        // Cada hilo procesa las filas id, id + numThreads, id + 2*numThreads...
        // Así no se solapan y no hace falta sincronizar
        for (int row = id; row < original.getHeight(); row += numThreads) {
            for (int col = 0; col < original.getWidth(); col++) {
                int rgb = original.getRGB(col, row);

                int alpha = (rgb >> 24) & 0xFF;
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                int gris = (red + green + blue) / 3;

                resultado.setRGB(col, row, (alpha << 24) | (gris << 16) | (gris << 8) | gris);
            }
        }
    }
}
