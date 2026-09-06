import java.util.concurrent.Semaphore;

public class p5{

    public static void main(String []args){

        int numHilos = Integer.parseInt(args[0]);
        int totalVentas = Integer.parseInt(args[1]);

        Thread[] hilos = new Thread[numHilos];
        Caja caja = new Caja(totalVentas);

        for (int i = 0; i < numHilos; i++) {
            hilos[i] = new Thread(new Empleado(caja),"" +i);
            hilos [i].start();
            
        }

        for (int i = 0; i < numHilos; i++) {

            try {
               hilos[i].join(); 
            } catch (Exception e) {
                
            }
        }

        System.out.println("Programa terminado , ventas restantes :"+caja.verVentas());

    }
}

class Caja{

    int cont;
    Semaphore sem;

    public Caja(int cont){
        this.cont = cont;
        this.sem = new Semaphore(1,true);
    }

    public boolean venta(String id){

        boolean res = false;

        try {
            sem.acquire();
        } catch (Exception e) {}

        try {
            
            if(cont > 0){
                System.out.println("Soy el empleado "+id+ " y voy a registrar una venta.");
                cont--;

                try {
                    Thread.sleep(2000);
                } catch (Exception e) {}
                System.out.println("Soy el empleado "+id+ " y he registrado una venta , ventas restantes : "+verVentas()+ ".");
                res = true;
            }

        } finally {
            sem.release();
        }

        return res;

    }

    public int verVentas (){
        return this.cont;
    }

}

class Empleado implements Runnable{
    int cont;
    Caja caja;

    public Empleado(Caja caja){
        this.caja = caja;
        this.cont = 0;
    }

    public void run(){

        System.out.println("Hola soy el empleado "+Thread.currentThread().getName());

        while(caja.venta(Thread.currentThread().getName())){
            cont++;

        }

        System.out.println("El empleado "+Thread.currentThread().getName()+" a terminado , hizo "+cont+" ventas.");

    }
}