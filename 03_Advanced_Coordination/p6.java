public class p6{

    public static void main(String []args){

        int limPlatos = Integer.parseInt(args[0]);
        int limBarra = Integer.parseInt(args[1]);

        int numCocineros = Integer.parseInt(args[2]);
        int numCamareros = Integer.parseInt(args[3]);

        Barra barra = new Barra(limBarra, limPlatos);

        Thread []camareros = new Thread[numCamareros];
        Thread []cocineros = new Thread[numCocineros];

        for (int i = 0; i < numCamareros; i++) {
            camareros[i] = new Thread(new Camarero(barra), "" + i);
            camareros[i].start();
            
        }

        for (int i = 0; i < numCocineros; i++) {
            cocineros[i] = new Thread(new Chef(barra),"" + i);
            cocineros[i].start();
            
        }

        for (int i = 0; i < numCamareros; i++) {

           try {
                 camareros[i].join();
            } catch (Exception e) {
            }
            
        }

        for (int i = 0; i < numCocineros; i++) {

        try{
            cocineros[i].join();
        }catch(Exception e) {
        }
            
            
        }

        System.out.println("Jornada terminada");
    
    }

}

class Camarero implements Runnable{

    Barra barra;
    int cont;

    public Camarero(Barra barra){
        this.barra = barra;
        this.cont = 0;
    }

    public void run(){

        System.out.println("Nuevo camarero disponible con id :"+Thread.currentThread().getName());
        while(barra.llevar(Thread.currentThread().getName())){

            try {
                Thread.sleep(500);
            } catch (Exception e) {
                // TODO: handle exception
            }
        }
    }

}

class Chef implements Runnable{

    Barra barra;
    int cont;

    public Chef(Barra barra){
        this.barra = barra;
        this.cont = 0;
    }

    public void run(){
        System.out.println("Nuevo cocinero disponible con id :"+Thread.currentThread().getName());
        while(barra.cocinar(Thread.currentThread().getName())){

            try {
                Thread.sleep(500);
            } catch (Exception e) {
                // TODO: handle exception
            }

        }
    }

}

class Barra{

    int platos;
    int total;
    int cont;
    int actual;

    public Barra(int platos,int total){
        this.platos = platos;
        this.total = total;
        this.cont = 0;
        this.actual = 0;
    }

    public synchronized boolean cocinar(String id){

        if(total <= cont){
            notifyAll();
            return false;
        }
        while(actual >= platos){

            try {
                wait();
            } catch (Exception e) {
               
            }
            
            if(total <= cont){
            notifyAll();
            return false;
        }
        }    

            System.out.println("Cocinero con id "+id+" se dispone a cocinar un nuevo plato.");
            actual++;
            total--;
            System.out.println("Cocinero con id "+id+" hizo un plato mas. Platos en barra : "+actual+" , platos restantes : "+total);
            notifyAll();
            return true;
        
    }

    public synchronized boolean llevar(String id){

        if(total <= cont){
            notifyAll();
            return false;
        }
        while(actual == 0) {

            if(total <= cont){
            notifyAll();
            return false;
        }

            try {
                wait();
            } catch (Exception e) {
               
            }

}
            System.out.println("El camarero con id "+id+" se dispone a llevarse un plato.");
            actual--;
            System.out.println("El camarero con id "+id+" se llevo un plato , platos en barra restantes : "+actual);
            notifyAll();
            return true;
        

    }

}