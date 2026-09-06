
public class p1 {

    public static void main(String[] args) {

        int numHilos = Integer.parseInt(args[0]);

        Thread[] hilosR = new Thread[numHilos];
        for (int i = 0; i < numHilos; i++) {
            hilosR[i] = new Thread(new MyThreadR(), "R" + i);
            hilosR[i].start();
        }

        MyThreadT[] hilosT = new MyThreadT[numHilos];
        for (int i = 0; i < numHilos; i++) {
            hilosT[i] = new MyThreadT("T" + i);
            hilosT[i].start();
        }

        for (int i = 0; i < numHilos; i++) {
            try {
                hilosR[i].join();
                hilosT[i].join();
            } catch (InterruptedException e) {
            }

        }
    }
}

class MyThreadT extends Thread {

    public MyThreadT(String name) {
        super(name);
    }

    public void run() {
        System.out.println("Hello world , Iḿ the java thread number " + getName());

        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
        }

        System.out.println("Bye from thread number " + getName());
    }

}

class MyThreadR implements Runnable {

    public MyThreadR() {

    }

    public void run() {
        System.out.println("Hello world , Iḿ the java thread number " + Thread.currentThread().getName());

        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
        }
        System.out.println("Bye from thread number " + Thread.currentThread().getName());
    }
}