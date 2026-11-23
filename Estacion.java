package pkg.trenes;

public class Estacion {
    
    private String nombre;
    private boolean discapacitados;
    private double trenmult;

    public Estacion(String nombre, boolean discapacitados, double trenmult){
        this.nombre = nombre;
        this.discapacitados = discapacitados;
        this.trenmult = trenmult;
    }

    protected String getNombre(){

        return this.nombre;
    }
    protected boolean getDiscapacitados(){
        return this.discapacitados;
    }
    protected  double getTrenmult(){
        return this.getTrenmult();
    }
}
