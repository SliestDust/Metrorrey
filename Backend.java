package Metrorrey;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.io.*;

import org.jgrapht.Graphs;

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

}

public class Backend {
	
	//mapa para guardar de String nombre de la estación y de Integer su valor heurístico hasta la estación origen
	private static HashMap<String,Integer>mapaHeuristico= new HashMap<>();
	private static HashMap<String,Integer> nodos= new HashMap<>();
	private static PriorityQueue<Nodo> recorrido = new PriorityQueue();
	

	
	private static void calcularAEstrella(GrafoAEstrella grafo, Estacion origen, Estacion fin){
		if(origen.equals(fin)){
			return;
		}

		int peso = mapaHeuristico.get(origen.getNombre());

		Nodo node = new Nodo(origen, peso, null);

		for(AristaAEstrella aristas: grafo.edgesOf(origen)){
			Estacion posible = Graphs.getOppositeVertex(grafo, aristas, origen);
			int vh = mapaHeuristico.get(posible.getNombre());
			double vr = grafo.getParamReal(posible, origen);
			int vf = vh + (int)vr;
			Nodo hijo = new Nodo(posible, vf, node);
			recorrido.add(hijo);
		}
	}

	private static void calcularAEstrellaAux(GrafoAEstrella grafo, Estacion anterior, Estacion actual, Estacion fin, Nodo padre, int realsum){
		if(actual.equals(fin)){
			return;
		}

		realsum += grafo.getParamReal(actual);
		int peso = mapaHeuristico.get(actual.getNombre()) + 
	}

	// Constantes para la lectura del programa
	final int MAX_ESTACIONES = 100;
	int longitud = 0;
	//Array para guardar la tabla de estaciones, 
	Estacion estaciones[] = new Estacion[MAX_ESTACIONES];
	GrafoAEstrella grafo;

	// origen es la estación final es desde este desde donde calcularemos la heurística de cada estación respecta a esta
	// la heuristica empleada antes de esta función es el tiempo mínimo de una estación a otra
	private static double valoresHeuristicos(Estacion origen, GrafoAEstrella grafo,Estacion anterior, HashMap<String,Integer> mapaDeNodos){
		int heuristica;
		if(mapaHeuristico.isEmpty()){
			heuristica=0;
			mapaHeuristico.put(origen.getNombre(),heuristica);
			for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
				mapaDeNodos.put(origen.getNombre(),0);
				valoresHeuristicos( Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen, mapaDeNodos);
			}
		}
		else{
			heuristica=mapaHeuristico.get(anterior.getNombre());
			if(!mapaHeuristico.containsKey(origen.getNombre())){
				int valor=(int)grafo.getHeuristica(origen, anterior);
				heuristica=valor+heuristica;
				mapaHeuristico.put(origen.getNombre(), heuristica);
				for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
					mapaDeNodos.put(origen.getNombre(),0);
					valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen,mapaDeNodos);
				}
			}
			// comprobamos si esta en el mapaHeuristico si su valor heuristico puede ser todavía menor
        else if((heuristica+grafo.getHeuristica(origen, anterior))<mapaHeuristico.get(origen.getNombre())){
            heuristica+=grafo.getHeuristica(origen,anterior);
            if(heuristica<mapaHeuristico.get(origen.getNombre())){
                mapaHeuristico.replace(origen.getNombre(), heuristica);
            }
            for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
                mapaDeNodos.put(origen.getNombre(),0);
                valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen, mapaDeNodos);
            }
        }
		}
		return 0;
	}

	// el metodo de aquí se usa para imprimir la heurística final que genera el metodo de arriba
	private static void imprimir(Estacion origen, GrafoAEstrella grafo){
		String elemento=origen.getNombre();
		if(nodos.containsKey(elemento)){
			return;
		}
		else{
			nodos.put(elemento, null);
			System.out.println("Estacion " + elemento + " valor heuristico: "+ mapaHeuristico.get(elemento));
			for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
				imprimir(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo);
			}
		}
		return;
	}

	private void crearGrafo() throws Exception{
		grafo = new GrafoAEstrella();
		String row;
		try (FileInputStream fis = new FileInputStream("src/main/java/Metrorrey/tablas/Estaciones.csv"); Scanner sc = new Scanner(fis,"ISO-8859-1");) {
			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[;\n]");
			while(sc.hasNext()){
				estaciones[longitud] = new Estacion(sc.next(),sc.next(),sc.next(),sc.next());
				// System.out.println(estaciones[i].toString());
				longitud++;
			}
		}
		try (FileInputStream fis = new FileInputStream("src/main/java/Metrorrey/tablas/Conexiones.csv"); Scanner sc = new Scanner(fis,"ISO-8859-1");) {
			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[;\n]");
			while(sc.hasNext()){
				String aux = sc.next();
				if(aux.equals("")){
					break;
				}
				Estacion aux1 = estaciones[buscarEstacion(aux)];
				Estacion aux2 = estaciones[buscarEstacion(sc.next())];
				sc.next(); // saltamos dos datos que no se usan
				sc.next();
				grafo.conectarVertices(aux1,aux2,Double.parseDouble(sc.next()),Double.parseDouble(sc.next()));
			}
		}

	}
	private int buscarEstacion(String estacion) {
		for(int i = 0; i < longitud; i++){
			if(estaciones[i].getNombre().equalsIgnoreCase(estacion)){
				return i;
			}
		}
		System.out.println("Error en el excel, estacion no encontrada: "+estacion);
		return -1;
	}


	public static void main (String [] args) throws Exception{
		Backend back = new Backend();
		back.crearGrafo();
		System.out.println(back.buscarEstacion("Colonia Obrera"));
	}
	

}
