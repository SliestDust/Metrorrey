package Metrorrey;

public class Estacion {
    
    private String nombre;
    private int linea;
    private boolean discapacitados;
    private boolean esNexo;
    private double trenmult;

    public Estacion(String nombre, String linea, String discapacitados, String nexo){
        this.nombre = nombre;
	this.linea = Integer.parseInt(linea);
        this.discapacitados = sToBool(discapacitados);
        this.esNexo = sToBool(nexo);
	this.trenmult = 0;
    }
    
    private boolean sToBool(String bool){
	return "si".equalsIgnoreCase(bool);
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
    @Override
	public String toString(){
	return "Estacion: "+ nombre + ", Linea " + linea + ", discapacitados " + discapacitados + ", esNexo " + esNexo + ", trenmult " + trenmult;
    }
}
