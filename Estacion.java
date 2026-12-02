package Metrorrey;
import java.util.Arrays;
public class Estacion {

	private String nombre;
	private boolean lineas[] = new boolean[3];
	private boolean discapacitados;
	private boolean esNexo;
	private double trenmult;

	public Estacion(String nombre, String linea, String discapacitados, String nexo){
		this.nombre = nombre;
		int aux = Integer.parseInt(linea);
		this.discapacitados = sToBool(discapacitados);
		this.esNexo = sToBool(nexo);
		this.trenmult = 0;
		lineas[aux-1] = true;
	}
	public void addLinea(String linea){
		if(!esNexo){
			System.out.println("Error, añadido a " + nombre +" lineas extra sin ser Nexo "+ toString());	
		}
		int aux = Integer.parseInt(linea);
		lineas[aux-1] = true;
	}
	private boolean sToBool(String bool){
		return !"NO".equalsIgnoreCase(bool);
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
	protected boolean[] getLinea(){
		return lineas;
	}
    protected boolean getNexo(){
        return this.esNexo;
    }
	@Override
	public String toString(){
		return "Estacion: "+ nombre + ", Linea " + Arrays.toString(lineas) + ", discapacitados " + discapacitados + ", esNexo " + esNexo + ", trenmult " + trenmult;
	}
}
