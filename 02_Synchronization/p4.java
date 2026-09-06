//import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.*;

public class p4 {

    public static void main(String[] args) {

        Counter contador = new Counter();

        int numHilos = Integer.parseInt(args[0]);

        Lock lock = new ReentrantLock();

        Thread hilos[] = new Thread[numHilos];

        for (int i = 0; i < numHilos; i++) {
            hilos[i] = new Thread(new MyTask(contador),""+i);// aqui se le pasaria el lock
            hilos[i].start();
            
        }

        for (int i = 0; i < numHilos; i++) {

            try {
                hilos[i].join();
            } catch (InterruptedException e) {}
            
        }
      System.out.println("Progam has terminated , contador : "+contador.getContador());  
    }
    
}

class MyTask implements Runnable{     
    Counter contador;
    //Lock lock;

    public MyTask(Counter contador){// como tiene que ser compartido lo mandamos por parametros , le pasariamos el lock
        this.contador = contador;
        //this.lock = lock;
        //this.lock = new ReentrantLock(); cada hilo trabajaria con su candado entonces no hay exclusion mutua
    }

    public void run(){

        System.out.println("Hello world, I’m the java thread number "+Thread.currentThread().getName()+" Contador :"+contador.getContador());//pasar el lock como parametro e implementarlo ahi

        try {
            Thread.sleep(100);  
            //lock.lock(); implementar el lock
        
        /*   tervera forma de hacerlo , synchronized no funcionacon valores rpimitivos ( int string boolean)                                                                                                                           
        synchronized(contador){ 
            contador.increment();
        }
        */

        
            contador.increment();
        } catch (InterruptedException e) {}

        System.out.println("Bye from thread number "+Thread.currentThread().getName()+" Contador : "+contador.getContador());//pasar el lock como parametro e implementarlo ahi

    }
}
/*
class Counter {
    int contador;
    Lock lock;

    public Counter(){
        this.contador = 0; // inicializar aqui o está mal
        this.lock = new ReentrantLock(); // inicializamos el lock
    }

    public  void increment(){// poner try finally para asegurarte que siempre se ejecute , si no no da la puntuacion completa

        lock.lock();
        
        try{
        contador++;
        }
        finally{
        lock.unlock();
        }
        
    }

    public  int getContador(){ 
        
        lock.lock();

        try{
          return contador;  
        }
        finally{
            lock.unlock();
        }

        
    }
}
 */

class Counter {
    int  contador;

    public Counter(){
        this.contador = 0; 
    }

    public synchronized void increment(){ // primera forma de poner el synchronized
       /* segunda forma de poner el synchronized
        synchronized(this){
            this.contador++;
        }
        */
        this.contador++;
    }

    public synchronized int getContador(){ // primera forma de poner el synchronized
        /*segunda forma de poner el synchronized 
        synchronized(this){
            return this.contador;
        }
        */
        return this.contador;
    }
}
/* con atomicInteger
class Counter {
    private AtomicInteger  contador;

    public Counter(){
        this.contador = new AtomicInteger(0);
    }

    public  void increment(){
        contador.getAndIncrement();
    }

    public  int getContador(){ 
        return contador.get();
    }
}
*/


/*
class Counter {
    int contador;
    Lock lock; // solo creamos una instancia de contador asi que creamos un candado solo para cada contador , si no lo hacemos en MyTask

    public Counter(){
        this.contador = 0; // inicializar aqui o está mal
        this.lock = new ReentrantLock(); // inicializamos el lock
    }

    public  void increment(){// poner try finally para asegurarte que siempre se ejecute , si no no da la puntuacion completa

        lock.lock();
        
        try{
        contador++;
        }
        finally{
        lock.unlock();
        }
        
    }

    public  int getContador(){ 
        
        lock.lock();

        try{
          return contador;  
        }
        finally{
            lock.unlock();
        }

        
    }
}
 */

