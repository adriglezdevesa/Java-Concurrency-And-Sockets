import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class p7{

    public static void main (String []args){

int numEquipo = Integer.parseInt(args[0]);

        Thread exploradores[] = new Thread[numEquipo];

       AtomicBoolean tesoro = new AtomicBoolean(false);

        for (int i = 0; i < numEquipo; i++) {
 CyclicBarrier barrera = new CyclicBarrier(3);
            for (int j = 0; j < 3; j++) {
            exploradores[i] = new Thread(new Explorador(barrera, i, j,tesoro));
            exploradores[i].start();
            
         }
            
        }

        for (int i = 0; i < numEquipo; i++) {

            for (int j = 0; j < 3; j++) {

                try {
                   exploradores[i].join(); 
                } catch (Exception e) {
                    // TODO: handle exception
                }
                   
         }
            
        }

        System.out.println("Ejercicio terminado");
        
    }

}


class Explorador implements Runnable{
    int equipo;
    int id;
    AtomicBoolean tesoro;
    CyclicBarrier barrera;

    public Explorador(CyclicBarrier barrera,int equipo , int id,AtomicBoolean tesoro){
        this.equipo = equipo;
        this.id = id;
        this.barrera = barrera;
        this.tesoro = tesoro;

    }

    public void run(){

        for (int i = 0; i < 4; i++) {
             System.out.println("Equipo "+equipo+" , explorador "+id+" alcanza el siguiente punto , "+i);

             try {
                Thread.sleep(500);
                barrera.await();
             } catch (Exception e) {
                // TODO: handle exception
             }
        }

        if(!tesoro.get()){
            tesoro.set(true);
            System.out.println("Tesoro alcanzado por "+id+ " del equipo "+equipo);

        }

       

    }

}
