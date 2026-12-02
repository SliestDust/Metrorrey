package Metrorrey;

import java.security.KeyStore.Entry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.io.*;

import org.jgrapht.Graphs;

import javafx.util.Pair;

public class Backend {

	// mapa para guardar de String nombre de la estación y de Integer su valor
	// heurístico hasta la estación origen
	static HashMap<String, Integer> mapaHeuristico = new HashMap<>();
	static HashMap<String, Integer> nodos = new HashMap<>();
	static HashMap<String, Integer> visitadas = new HashMap<>();
	// origen es la estación final es desde este desde donde calcularemos la
	// heurística de cada estación respecta a esta
	// la heuristica empleada antes de esta función es el tiempo mínimo de una
	// estación a otra

	// Constantes para la lectura del programa
	final static int MAX_ESTACIONES = 100;
	static int longitud = 0;
	// Array para guardar la tabla de estaciones,
	static Estacion estaciones[] = new Estacion[MAX_ESTACIONES];
	static GrafoAEstrella grafo;
	static ArrayList<String> recorrido = new ArrayList<>();
	static PriorityQueue<Nodo> listaEstaciones = new PriorityQueue<>();

	public Backend(){
		try {crearGrafo();} // CAMBIAR, solo se debería llamar 1 vez en inicializacion de grafo
		catch (Exception e){
			System.out.println("Error al crearGrafo, ABORTANDO");
		}
	}

	private static double valoresHeuristicos(Estacion origen, GrafoAEstrella grafo, Estacion anterior,
			HashMap<String, Integer> mapaDeNodos) {
		int heuristica;
		if (mapaHeuristico.isEmpty()) {
			heuristica = 0;
			mapaHeuristico.put(origen.getNombre(), heuristica);
			for (AristaAEstrella aristaDestino : grafo.edgesOf(origen)) {
				mapaDeNodos.put(origen.getNombre(), 0);
				valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen, mapaDeNodos);
			}
		} else {
			heuristica = mapaHeuristico.get(anterior.getNombre());
			if (!mapaHeuristico.containsKey(origen.getNombre())) {
				int valor = (int) grafo.getHeuristica(origen, anterior);
				heuristica = valor + heuristica;
				mapaHeuristico.put(origen.getNombre(), heuristica);
				for (AristaAEstrella aristaDestino : grafo.edgesOf(origen)) {
					mapaDeNodos.put(origen.getNombre(), 0);
					valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen,
							mapaDeNodos);
				}
			}
			// comprobamos si esta en el mapaHeuristico si su valor heuristico puede ser
			// todavía menor
			else if ((heuristica + grafo.getHeuristica(origen, anterior)) < mapaHeuristico.get(origen.getNombre())) {
				heuristica += grafo.getHeuristica(origen, anterior);
				if (heuristica < mapaHeuristico.get(origen.getNombre())) {
					mapaHeuristico.replace(origen.getNombre(), heuristica);
				}
				for (AristaAEstrella aristaDestino : grafo.edgesOf(origen)) {
					mapaDeNodos.put(origen.getNombre(), 0);
					valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo, origen,
							mapaDeNodos);
				}
			}
		}
		return 0;
	}

	// el metodo de aquí se usa para imprimir la heurística final que genera el
	// metodo de arriba
	private static void imprimir(Estacion origen, GrafoAEstrella grafo) {
		String elemento = origen.getNombre();
		if (nodos.containsKey(elemento)) {
			return;
		} else {
			nodos.put(elemento, null);
			System.out.println("Estacion " + elemento + " valor heuristico: " + mapaHeuristico.get(elemento));
			for (AristaAEstrella aristaDestino : grafo.edgesOf(origen)) {
				imprimir(Graphs.getOppositeVertex(grafo, aristaDestino, origen), grafo);
			}
		}
		return;
	}

	private static Nodo calcularAEstrella(GrafoAEstrella grafo, Estacion origen, Estacion fin, Nodo padre,int realsum) {
		Nodo node = padre;
		if (padre == null) {
			// creacion del primer padre de todos
			node = new Nodo(origen, 0, padre);
		}
		if (origen.equals(fin)) {
			return node;
		}
		int peso = mapaHeuristico.get(origen.getNombre());
		for (AristaAEstrella aristas : grafo.edgesOf(origen)) {
			Estacion posible = Graphs.getOppositeVertex(grafo, aristas, origen);
			int vh = mapaHeuristico.get(posible.getNombre());
			double vr = grafo.getParamReal(posible, origen);
			// valor de la función A*
			int vf = vh + (int) vr;
			int valorYaContenido=0;
			// este if se usa para no añadir a la pila nodos cuyo nuevo resultado es mayor que el que ya presentan
			if (visitadas.containsKey(posible.getNombre())) {
				valorYaContenido=visitadas.get(posible.getNombre());
				if(valorYaContenido<=vf+realsum){
					continue;
				}
				else{
					visitadas.replace(posible.getNombre(),vf +realsum);
				}
			}
			// creamos al hijo con el peso total hasta llegar allí
			Nodo hijo = new Nodo(posible, vf + realsum, node);
			listaEstaciones.add(hijo);
			visitadas.put(posible.getNombre(), vf + realsum);
		}
		// aqui obtenemos de la priorityqueue la estacion que su valor f=h+g es el menor 
		Nodo proximaMenorPeso = listaEstaciones.poll();
		Estacion proximaMenorEstacion = proximaMenorPeso.getEstacion();
		int h = mapaHeuristico.get(proximaMenorEstacion.getNombre());
		int tiempoReal = proximaMenorPeso.getPeso() - h;
		return calcularAEstrella(grafo, proximaMenorEstacion, fin, proximaMenorPeso, tiempoReal);

	}

	private static void imprimirCamino(Nodo nodo) {
		ArrayList<Nodo> recorr = new ArrayList<>();
		while (nodo != null) {
			recorr.addLast(nodo);
			nodo = nodo.getPadre();
		}
		int i = 0;
		while (i < recorr.size() - 1) {
			String esta = recorr.get(recorr.size() - i - 1).getEstacion().getNombre();
			System.out.print(esta + "->");
			i++;
		}
		System.out.println(recorr.get(0).getEstacion().getNombre());
	}


	private static void crearGrafo() throws Exception {
		grafo = new GrafoAEstrella();
		String nombreEstacion;
		int pos;
		try (FileInputStream fis = new FileInputStream("tablas/Estaciones.csv");
				Scanner sc = new Scanner(fis, "ISO-8859-1");) {
			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[;\n]");
			while (sc.hasNext()) {
				nombreEstacion = sc.next();
				pos = buscarEstacion(nombreEstacion);
				if(pos == -1){
					estaciones[longitud] = new Estacion(nombreEstacion, sc.next(), sc.next(), sc.next());
					longitud++;
				} else {
					estaciones[pos].addLinea(sc.next());
					sc.next(); // deshechamos valores repetidos
					sc.next(); 
				}	
				// System.out.println(estaciones[i].toString());
			}
				}
		try (FileInputStream fis = new FileInputStream("tablas/Conexiones.csv");
				Scanner sc = new Scanner(fis, "ISO-8859-1");) {
			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[;\n]");
			while (sc.hasNext()) {
				String aux = sc.next();
				if (aux.equals("")) {
					break;
				}
				Estacion aux1 = estaciones[buscarEstacion(aux)];
				Estacion aux2 = estaciones[buscarEstacion(sc.next())];
				sc.next(); // saltamos dos datos que no se usan
				sc.next();
				grafo.conectarVertices(aux1, aux2, Double.parseDouble(sc.next()), Double.parseDouble(sc.next()));
			}
				}

	}

	private static int buscarEstacion(String estacion) {
		for (int i = 0; i < longitud; i++) {
			if (estaciones[i].getNombre().equalsIgnoreCase(estacion)) {
				return i;
			}
		}
		//System.out.println("Error en el excel, estacion no encontrada: " + estacion);
		return -1;
	}


	// funcion que se llama desde Frontend para obtener el camino mas corto, devuelve lo que se tarda, 
	// seguido de las estaciones que estan en el camino
	public Pair<Integer, ArrayList<Nodo>> calcularRutaYTiempo (String or, String ds, java.time.LocalTime horaSalida, boolean[] opciones){
		boolean existe = true;
		int origen;
		int destino;
		origen = buscarEstacion(or);
		destino = buscarEstacion(ds);
		if (origen == -1 || destino == -1) {
			existe = false;
		}
		if (!existe) {
			System.out.println("Error una de las estaciones no existe");
		} else {
			valoresHeuristicos(estaciones[buscarEstacion(ds)], grafo, null, nodos);
			nodos.clear();
			imprimir(estaciones[buscarEstacion(ds)], grafo);
		}
		Nodo nodo = calcularAEstrella(grafo, estaciones[origen], estaciones[destino], null, 0);
		System.out.println("\n");
		System.out.println("El tiempo en llegar a " + ds + " desde " + or + " sera de:");
		int tiempo = nodo.getPeso();
		if ((tiempo % 60) != 0) {
			int minutos = tiempo / 60;
			int segundos = tiempo % 60;
			System.out.println(minutos + " minutos " + segundos + " segundos");
		} else {
			System.out.println(tiempo / 60 + " minutos");
		}
		imprimirCamino(nodo);

		ArrayList<Nodo> recorr = new ArrayList<>();
		while (nodo != null) {
			recorr.addLast(nodo);
			nodo = nodo.getPadre();
		}
		return new Pair<Integer, ArrayList<Nodo>>(tiempo, recorr);
	}

	public static void main(String[] args) throws Exception {
		Backend back = new Backend();
		back.crearGrafo();
		boolean existe = true;
		String or = "Sendero";
		String ds = "Talleres";
		int origen;
		int destino;
		origen = back.buscarEstacion(or);
		destino = back.buscarEstacion(ds);
		if (origen == -1 || destino == -1) {
			existe = false;
		}
		if (!existe) {
			System.out.println("Errror una de las estaciones no existe");
		} else {
			valoresHeuristicos(estaciones[buscarEstacion(ds)], grafo, null, nodos);
			nodos.clear();
			imprimir(estaciones[buscarEstacion(ds)], grafo);
		}
		Nodo nodo = calcularAEstrella(grafo, estaciones[origen], estaciones[destino], null, 0);
		System.out.println("\n");
		System.out.println("El tiempo en llegar a " + ds + " desde " + or + " sera de:");
		int tiempo = nodo.getPeso();
		if ((tiempo % 60) != 0) {
			int minutos = tiempo / 60;
			int segundos = tiempo % 60;
			System.out.println(minutos + " minutos " + segundos + " segundos");
		} else {
			System.out.println(tiempo / 60 + " minutos");
		}
		imprimirCamino(nodo);

	}

}
