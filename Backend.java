package Metrorrey;

import java.security.KeyStore.Entry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Arrays;
import java.time.Duration;
import java.time.LocalTime;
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
	final static int MAX_ESTACIONES_POR_LINEA = 20;
	static int longitud = 0;
	// Array para guardar la tabla de estaciones,
	static Estacion estaciones[] = new Estacion[MAX_ESTACIONES];
	static GrafoAEstrella grafo;
	static ArrayList<String> recorrido = new ArrayList<>();
	static PriorityQueue<Nodo> listaEstaciones = new PriorityQueue<>();

	// Array para guardar tiempo que tardan los trenes desde que salen hasta una cierta estacion,
	static int tiempoHastaEstacion[][];
	static int longitudLineas [];
	static Estacion estacionesLinea[][];

	// Array para los horarios de los trenes
	static LocalTime franjas[][] = new LocalTime[3][];
	static int frequencia[][] = new int[3][];

	public Backend() {

		try {crearGrafo();} // CAMBIAR, solo se debería llamar 1 vez en inicializacion de grafo
		catch (Exception e){
			System.out.println("Error al crearGrafo, ABORTANDO");
		}
		inicializarTiempos();
	}

	private void inicializarTiempos(){

		tiempoHastaEstacion = new int [3][];
		estacionesLinea = new Estacion [3][];
		longitudLineas = new int[3];
		Estacion cursor;
		int i = 0;
		int j = 0;
		estacionesLinea[2] = new Estacion[MAX_ESTACIONES_POR_LINEA];
		while(!estaciones[j].getNombre().equals("Sendero")){
		//System.out.println(estaciones[j].getNombre()+"11");
			estacionesLinea[2][i] = estaciones[j];
			j++;
			i++;
		}
		longitudLineas[2] = i;
		i = 0;
		estacionesLinea[1] = new Estacion[MAX_ESTACIONES_POR_LINEA];
		while(!estaciones[j].getNombre().equals("General I. Zaragoza")){
		//System.out.println(estaciones[j].getNombre()+"22");
			estacionesLinea[1][i] = estaciones[j];
			j++;
			i++;
		}
		estacionesLinea[1][i] = estaciones[j];
		j++;
		longitudLineas[1] = i+1;
		i = 0;
		estacionesLinea[0] = new Estacion[MAX_ESTACIONES_POR_LINEA];
		while(estaciones[j] != null){
			estacionesLinea[0][i] = estaciones[j];
			i++;
			j++;
		}
		longitudLineas[0] = i;
		inicializarTiemposAux(1, estaciones[buscarEstacion("Talleres")], estaciones[buscarEstacion("Exposición")]);
		inicializarTiemposAux(2, estaciones[buscarEstacion("Sendero")], estaciones[buscarEstacion("General I. Zaragoza")]);
		inicializarTiemposAux(3, estaciones[buscarEstacion("General I. Zaragoza")], estaciones[buscarEstacion("Hospital Metropolitano")]);
		System.out.println("Horario del tren L1:"+Arrays.toString(tiempoHastaEstacion[0]));
		System.out.println("Horario del tren L2:"+Arrays.toString(tiempoHastaEstacion[1]));
		System.out.println("Horario del tren L3:"+Arrays.toString(tiempoHastaEstacion[2]));
	}

	private void inicializarTiemposAux(int linea, Estacion origen, Estacion fin){
		int horario[] = tiempoHastaEstacion[linea-1];
		horario = new int [MAX_ESTACIONES_POR_LINEA];
		int i = 1;
		double acum = 0;
		while(i< longitudLineas[linea-1]){
			acum += grafo.getEdge(estacionesLinea[linea-1][i-1],estacionesLinea[linea-1][i]).getParamReal();
			horario[i] = (int)acum;
			i++;
		}
		tiempoHastaEstacion[linea-1] = horario;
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

	private static Nodo calcularAEstrella(GrafoAEstrella grafo, Estacion origen, Estacion fin, Nodo padre,int realsum, boolean minusvalido, LocalTime hora) {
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
			vf = tiempoExtra(vf, posible, node, minusvalido, hora);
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
		return calcularAEstrella(grafo, proximaMenorEstacion, fin, proximaMenorPeso, tiempoReal, minusvalido, hora);

	}

	private static int getIndice(Estacion estacion, int linea){
		int indice = 0;
		for (int i = 0; i < longitud; i++) {
			if (estacionesLinea[linea][i] == estacion) {
				indice = i;
			}
		}
		return indice;
	}
	
	private static int tiempoExtra(int vf, Estacion actual, Nodo padre, boolean minusvalido, LocalTime hora){
		if(padre.getPadre() == null){
			return vf;
		}

		Estacion abuelo = padre.getPadre().getEstacion();
		boolean abuelineas[] = abuelo.getLinea();
		boolean actulineas[] = actual.getLinea();
		int i = 0;
		boolean nuevotiempo = false;
		//3 hardcodeado porque solo pueden 3 líneas siempre
		while(i < 3 && !nuevotiempo){
			if(abuelineas[i] != actulineas[i] && minusvalido && !actual.getDiscapacitados()){
				nuevotiempo = true;
				int linea = 0;
				while(linea < 3 && actulineas[linea]){
					linea++;
				}
				int actuindice = getIndice(actual, linea);
				int padreindice = getIndice(padre.getEstacion(), linea);
				boolean direccion = padreindice < actuindice;
				LocalTime llegadaestacion = hora.plusMinutes(5);
				LocalTime llegadatren = sigTren(hora, padre.getEstacion(), linea, direccion);
				int diferencia = (int) Duration.between(llegadaestacion, llegadatren).toSeconds();
				if(diferencia < 0){
					diferencia += 24*60*60;
				}
				vf += diferencia;
			}
			else if(abuelineas[i] != actulineas[i]){
				nuevotiempo = true;
				int linea = 0;
				while(linea < 3 && actulineas[linea]){
					linea++;
				}
				int actuindice = getIndice(actual, linea);
				int padreindice = getIndice(padre.getEstacion(), linea);
				boolean direccion = padreindice < actuindice;
				LocalTime llegadaestacion = hora.plusSeconds(45);
				LocalTime llegadatren = sigTren(hora, padre.getEstacion(), linea, direccion);
				int diferencia = (int) Duration.between(llegadaestacion, llegadatren).toSeconds();
				if(diferencia < 0){
					diferencia += 24*60*60;
				}
				vf += diferencia;
			}
		}
		return vf;
	}

	/*
	 * Funcion que devuelve la hora de llegada del siguiente tren, tiene como parametros la hora actual, la estacion en la que se esta
	 * , la linea para la que se quiere el tren y la direccion en la que se espera
	 * direccion sera true si sigue el recorrido de la linea y false en caso contrario 
	 * Recorridos: Talleres->Exposicion, Sendero -> General I. Zaragoza, General I. Zaragoza -> Hospital
	 */
	private static LocalTime sigTren(LocalTime horaActual, Estacion estacion, int linea, boolean direccion){
		if(grafo == null){
			System.out.println("Error, llamada a siguiente tren antes de la inicializacion del grafo");
			return null;
		} 
		LocalTime horaSig = horaActual;
		int indice = 0;
		for (int i = 0; i < longitud; i++) {
			if (estacionesLinea[linea][i] == estacion) {
				indice = i;
			}
		}
		if (!estacionesLinea[linea][indice].getNombre().equalsIgnoreCase(estacion.getNombre())) {
			System.out.println("Error, estación no encontrada al buscar proximo tren");
			return null;
		}
		int secDesdeSalida = (direccion)?tiempoHastaEstacion[linea][indice]:tiempoHastaEstacion[linea][longitudLineas[linea]-1]-tiempoHastaEstacion[linea][indice];
		LocalTime horaSalidaTren = horaActual.minusSeconds(secDesdeSalida);
		LocalTime SalidaReal = null;
		int i = 0;
		while(franjas[linea][i*2]!=null  && (horaSalidaTren.isBefore(franjas[linea][i*2]) || horaSalidaTren.isAfter(franjas[linea][i*2+1]))){
			i++;
		}
		if(franjas[linea][i*2]==null){
			SalidaReal = franjas[linea][0];
		} else {
			SalidaReal = franjas[linea][i*2];
			while(SalidaReal.isBefore(horaSalidaTren)){
				SalidaReal.plusMinutes(frequencia[linea][i]);
			}
		}
		return SalidaReal;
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
					estaciones[longitud] = estaciones[pos];
					longitud++;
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
		try (FileInputStream fis = new FileInputStream("tablas/Horarios.csv"); Scanner sc = new Scanner(fis, "ISO-8859-1");) {
			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[:;\n]");
			int h1, h2, m1, m2, t;
			sc.nextLine();
			//System.out.println(sc.nextLine());
			int i = 0;
			int j = 0;
			for(int k = 0; k < 3; k++){
				franjas[k] = new LocalTime[20];
				frequencia[k] = new int[10];
			}
			while (sc.hasNext()) {
				h1 = sc.nextInt();	
				//System.out.println("_"+h1);
				if(h1 == -1){
					sc.nextLine();
					sc.nextLine();
					sc.nextLine();
					i++;
					j = 0;
					continue;
				}
				m1 = sc.nextInt();
				h2 = sc.nextInt();
				m2 = sc.nextInt();
				t = Integer.parseInt(sc.next());
				sc.next();
				franjas[i][j] = LocalTime.of(h1,m1);
				frequencia[i][j/2] = t;
				j++;
				franjas[i][j] = LocalTime.of(h2,m2);
				j++;
			}
		}
		// System.out.println(Arrays.toString(estaciones));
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
		mapaHeuristico.clear();
		visitadas.clear();
		nodos.clear();
		listaEstaciones.clear();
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
		Nodo nodo = calcularAEstrella(grafo, estaciones[origen], estaciones[destino], null, 0, opciones[0], horaSalida);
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
