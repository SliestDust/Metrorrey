package Metrorrey;

class Nodo implements Comparable<Nodo>{
		
	Estacion estacion;
	int peso;
	Nodo padre;

	public Nodo(Estacion estacion, int peso, Nodo padre){
		this.estacion = estacion;
		this.peso = peso;
		this.padre = padre;
	}

	@Override
	public int compareTo(Nodo otro){
		return Integer.compare(this.peso, otro.peso);
	}

	public Estacion getEstacion(){
		return this.estacion;
	}

	public int  getPeso(){
		return this.peso;
	}

	public Nodo getPadre(){
		return this.padre;
	}

}
