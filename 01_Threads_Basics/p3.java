
public class P3 {

    public static void main(String[] args) {
        
        int num_threads = Integer.parseInt(args[0]);
        String name = args[1]; 
        
        /*
        BufferedImage img = null;
        
        try {
            img = ImageIO.read( new File(name)); // 
        } catch (IOException ex) {
        }
        */
        BufferedImage resultImg = new BufferedImage (img.getWidth() , img.getHeight(), img.getType());
        
        BiWorker workers[] = new BiWorker[num_threads];
        
        for (int i = 0; i < num_threads; i++) {
            workers[i] = new BiWorker(""+i,img,resultImg,num_threads);
            workers[i].start();     
        }
        
        for (int i = 0; i < num_threads; i++) {
            
            try {
                workers[i].join();
            } catch (InterruptedException ex) {
            }            
        }
        
        try {
            ImageIO.write(resultImg, "png", new File("result.png"));
        } catch (IOException ex) {
        }     
    }
}

class MyImage{

BufferedImage img;
 String  estrategia;

public MyImage (String name , String  estrategia){
    
    this.estrategia = estrategia;
    
    try {
        img = ImageIO.read(new File (name));
    } catch (IOException ex) {
    }  
}

public MyImage( int width , int height , int type) {
    img = new BufferedImage(width, height, type);
}

    public int getFirstRow(int id , int num_threads) {
        int toret = 0;
        if(this.estrategia.equals("filas")){
            int numRowsPerThread = img.getHeight() / num_threads;
            toret = numRowsPerThread * id;
        }//else toret = 0 , por si es por columnas
        return toret;
    }

    public int getLastRow( int id , int num_threads) {
        int toret = 0 ;
        if(this.estrategia.equals("filas")){
            int numRoewsPerThread = img.getHeight() / num_threads;
            toret = numRoewsPerThread * (id+1) -1 ;
        }else toret = img.getHeight() -1;
        return toret;
    }
    
    public int getFirstColumn(int id , int num_threads) {
        int toret = 0;
        
        if(this.estrategia.equals("filas")){
            toret = 0;
        }else{
            int numColumnsPerThread = img.getWidth() / num_threads;
            toret = numColumnsPerThread * id;
        }
        return toret;
    }
    
    public int getLastColumn( int id , int num_threads) {
    int toret = 0;
    
    if(this.estrategia.equals("filas")) {
        toret = img.getWidth() -1;
    }else{
        int numColumnsPerThread = img.getWidth() / num_threads;
        toret = numColumnsPerThread * (id+1) -1;
    }    
    return toret;    
    }

}


class BiWorker extends Thread {
    /* al usar MyImage cambia eso
    BufferedImage or;
    BufferedImage fin;
    int num_threads;
    
    public BiWorker(String name,BufferedImage or , BufferedImage fin,int num_threads){
    super(name);
    this.or = or;
    this.fin = fin;
    this.num_threads = num_threads;
}
    */ 
    
    MyImage or;
    MyImage fin;
    int num_threads;
    
    public BiWorker(String name,MyImage or , MyImage fin,int num_threads){
    super(name);
    this.or = or;
    this.fin = fin;
    this.num_threads = num_threads;
}
    
    public void run(){
        System.out.println("Hello world, I’m the java thread number "+getName());
        
        int id = Integer.parseInt(getName());
        
        int firstRow = or.getFirstRow(id, num_threads);
        int lastRow = or.getLastRow(id, num_threads);
        int firstColumn = or.getFirstColumn(id, num_threads);
        int lastColumn = or.getLastColumn(id, num_threads);
        
                  
        for (int row = firstRow ; row <= lastRow; row+=num_threads) {
            for (int col = firstColumn; col <= lastColumn ; col++) {
                
                int rgbOr = or.img.getRGB(col, row); //primero columnas y luego filas
                
                int alpha = (rgbOr >> 24) & 0xFF; // desplazo 24 bits a la derecha y aplico esa mascara
                int red = (rgbOr >> 16) & 0xFF; // desplazo 16 bits a la derecha y aplico esa mascara
                int green = (rgbOr >> 8) & 0xFF; // desplazo 8 bits a la derecha y aplico esa mascara
                int blue = rgbOr & 0xFF; // aplico esa mascara
                
                int average = (red + green + blue ) / 3;
                
                int newColor = ( alpha << 24 ) | (average << 16 ) | ( average << 8 ) | (average ) ;
                
                fin.setRGB(col, row, newColor);
            }
        }
                
       /* 
        
        for (int row = id ; row < or.getHeight(); row+=num_threads) {
            for (int col = 0; col < or.getWidth(); col++) {
                
                int rgbOr = or.getRGB(col, row); //primero columnas y luego filas
                
                int alpha = (rgbOr >> 24) & 0xFF; // desplazo 24 bits a la derecha y aplico esa mascara
                int red = (rgbOr >> 16) & 0xFF; // desplazo 16 bits a la derecha y aplico esa mascara
                int green = (rgbOr >> 8) & 0xFF; // desplazo 8 bits a la derecha y aplico esa mascara
                int blue = rgbOr & 0xFF; // aplico esa mascara
                
                int average = (red + green + blue ) / 3;
                
                int newColor = ( alpha << 24 ) | (average << 16 ) | ( average << 8 ) | (average ) ;
                
                fin.setRGB(col, row, newColor);
            }
        }

*/
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            
        }

        System.out.println("Bye from thread number "+getName());
    }

}


