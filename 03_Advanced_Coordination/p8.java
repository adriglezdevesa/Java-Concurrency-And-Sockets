import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;

class p8{

    public static void main (String []args){
        int num = Integer.parseInt(args[0]);
        CountDownLatch inicio = new CountDownLatch(1);
        CountDownLatch fin = new CountDownLatch(num);
        Semaphore sem  = new Semaphore(1);
        Thread corredores[] = new Thread[num];

        for (int i = 0; i < num; i++) {
            corredores[i] = new Thread(new Corredor(inicio,fin,sem),""+i);
            corredores[i].start();
            
        }

        try {
            inicio.countDown();
            System.out.println("inicia la carrera");
            fin.await();
            System.out.println(" se ha terminado la carrera.");
            
        } catch (Exception e) {
            // TODO: handle exception
        }

    }
}

class Corredor implements Runnable{
    CountDownLatch inicio;
    CountDownLatch fin;
    Semaphore sem;

    public Corredor(CountDownLatch inicio , CountDownLatch fin , Semaphore sem){
        this.inicio = inicio;
        this.fin = fin;
        this.sem = sem;
    }

    public void run(){
        System.out.println("corredor "+Thread.currentThread().getName()+" listo para la carrera.");

        try {
            inicio.await();

            sem.acquire();

            Thread.sleep(500);

            System.out.println("Corredor "+Thread.currentThread().getName()+" avanza de posicion");

            fin.countDown();

            sem.release();
        } catch (Exception e) {
            // TODO: handle exception
        }

    }
}