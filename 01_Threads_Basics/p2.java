public class p2 {
    public static void main (String[] args){

        int numHilos = Integer.parseInt(args[0]);

        Thread hilos [] = new Thread[numHilos]; 

        
        /* sin compartir
         for (int i = 0; i < numHilos; i++) {
            hilos[i] = new Thread(new MyThread(),""+i);
            hilos[i].start();
            
        }
        */
        MyThread compartido = new MyThread();
        for (int i = 0; i < numHilos; i++) {
            hilos[i] = new Thread(compartido,"Compartido"+i);
            hilos[i].start();
            
        }

    


        for (int i = 0; i < numHilos; i++) {
            try {
                hilos[i].join();
            } catch (InterruptedException e) {}
        }

    } 
}

class MyThread implements Runnable {

    private ThreadLocal<Integer> mySum; //sin TreadLocal int mySum;

    public MyThread(){
        this.mySum = ThreadLocal.withInitial(()->0); //sin ThreadLocal this.mySum = 0;
    }

    public void run (){
    System.out.println("Hello world, I’m the java thread number "+Thread.currentThread().getName()+" mySum "+getMySum());

    for (int i = 0; i < 10; i++) {
        mySum.set(getMySum()+1);
        try {
        Thread.sleep(20);
    } catch (InterruptedException e) {}
 
    }



   
        System.out.println("Bye from thread number "+Thread.currentThread().getName()+" mySum "+getMySum());
   

    }

    public int getMySum(){
        return mySum.get(); //sin ThreadLocal return mySum
    }
}



