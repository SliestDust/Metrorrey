package pkg.trenes;

import java.security.KeyStore.Entry;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.io.*;
import org.jgrapht.Graphs;


public class Backend {
    //mapa para guardar de String nombre de la estación y de Integer su valor heurístico hasta la estación destino

    HashMap<String,Integer>mapaHeuristico= new HashMap<>();

    // Constantes para la lectura del programa
    final int MAX_ESTACIONES = 100;
    //Array para guardar la tabla de estaciones, 
    Estacion estaciones[] = new estaciones[MAX_ESTACIONES];
    GrafoAEstrella grafo;

    // oirgen es nuestra estación final y destino desde la que empezamos
    private double valoresHeuristicos(Estacion origen,Estacion destino, GrafoAEstrella grafo){
        int heuristica=0;
        // en este mapa almacenamos los nodos recorridos
        HashMap<String,Integer> mapaDeNodos=new HashMap<>();
        if(mapaHeuristico.isEmpty()){
            mapaHeuristico.put(origen.getNombre(),heuristica);
            for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
                mapaDeNodos.put(origen.getNombre(),0);
                valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), destino, grafo);
            }
        }
        else if(!mapaHeuristico.containsKey(origen.getNombre())){
            heuristica=mapaHeuristico.get(origen.getNombre())+heuristica;
            mapaHeuristico.put(origen.getNombre(), heuristica);
            for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
                mapaDeNodos.put(origen.getNombre(),0);
                valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), destino, grafo);
            }
        }
        else if(mapaHeuristico.containsKey(origen.getNombre()) && !mapaDeNodos.containsKey(origen.getNombre())){
            heuristica=mapaHeuristico.get(origen.getNombre())+heuristica;
            if(heuristica<mapaHeuristico.get(origen.getNombre())){
                mapaHeuristico.replace(origen.getNombre(), heuristica);
            }
            for(AristaAEstrella aristaDestino: grafo.edgesOf(origen)){
                valoresHeuristicos(Graphs.getOppositeVertex(grafo, aristaDestino, origen), destino, grafo);
            }
        }
        return 0;
    }
    private static  double calcular(GrafoAEstrella grafo,Estacion actual, Estacion destino){

        HashMap<String,Integer>mapa= new HashMap<>();

        return 0;

    }
    private static int crearGrafo(){
	grafo = new GrafoAEstrella();
	String row;
	int i = 0;
	try (FileInputStream fis = new FileInputStream("./tablas/Estaciones.csv"); Scanner sc = new Scanner(fis);) {
		sc.nextLine(); // se salta las cabeceras
		
		while(sc.HasNextLine()){
			System.out.println(sc.nextString() + "_____" + sc.nextString());
			i++;
		}
	}
    }

    

    public static void main(String [] args){
        GrafoAEstrella grafo = new GrafoAEstrella();
        Estacion hospitalMetropolitano = new Estacion("Hospital Metropolitano", false, 0);
        Estacion losAngeles = new Estacion("Los Angeles", false, 0);
        Estacion ruizCortines = new Estacion("Ruiz Cortines", false, 0);
        Estacion moderna = new Estacion("Moderna", false, 0);
        Estacion metalurgicos = new Estacion("Metalúrgicos", false, 0);
        Estacion felixUrestiGomez = new Estacion("Félix Uresti Gómez", false, 0);
        Estacion coloniaObrera = new Estacion("Colonia Obrera", false, 0);
        Estacion santaLucia = new Estacion("Santa Lucía", false, 0);
        Estacion generalIZaragoza = new Estacion("General I. Zaragoza", false, 0);
        Estacion padreMier = new Estacion("Padre Mier", false, 0);
        Estacion fundadores = new Estacion("Fundadores", false, 0);
        Estacion alameda = new Estacion("Alameda", false, 0);
        Estacion cuauhtemoc = new Estacion("Cuauhtémoc", false, 0);
        Estacion generalAnaya = new Estacion("General Anaya", false, 0);
        Estacion regina = new Estacion("Regina", false, 0);
        Estacion ninosHeroes = new Estacion("Niños Héroes", false, 0);
        Estacion universidad = new Estacion("Universidad", false, 0);
        Estacion anahuac = new Estacion("Anáhuac", false, 0);
        Estacion sanNicolas = new Estacion("San Nicolás", false, 0);
        Estacion santiagoTapia = new Estacion("Santiago Tapia", false, 0);
        Estacion sendero = new Estacion("Sendero", false, 0);
        Estacion talleres = new Estacion("Talleres", false, 0);
        Estacion sanBernabe = new Estacion("San Bernabé", false, 0);
        Estacion unidadModelo = new Estacion("Unidad Modelo", false, 0);
        Estacion aztlan = new Estacion("Aztlan", false, 0);
        Estacion penitenciaria = new Estacion("Penitenciaria", false, 0);
        Estacion alfonsoReyes = new Estacion("Alfonso Reyes", false, 0);
        Estacion mitras = new Estacion("Mitras", false, 0);
        Estacion simonBolivar = new Estacion("Simón Bolívar", false, 0);
        Estacion hospital = new Estacion("Hospital", false, 0);
        Estacion edison = new Estacion("Edison", false, 0);
        Estacion central = new Estacion("Central", false, 0);
        Estacion delGolfo = new Estacion("Del Golfo", false, 0);
        Estacion parqueFundadora = new Estacion("Parque Fundadora", false, 0);
        Estacion yGriega = new Estacion("Y Griega", false, 0);
        Estacion eloyCavazos = new Estacion("Eloy Cavazos", false, 0);
        Estacion lerdoDeTejada = new Estacion("Lerdo de Tejada", false, 0);
        Estacion exposicion = new Estacion("Exposición", false, 0);

        grafo.conectarVertices(hospitalMetropolitano, losAngeles, 120, 58);
        grafo.conectarVertices(losAngeles, ruizCortines, 120, 32);
        grafo.conectarVertices(ruizCortines, moderna, 60, 24);
        grafo.conectarVertices(moderna, metalurgicos, 120, 55);
        grafo.conectarVertices(metalurgicos, felixUrestiGomez, 120, 31);
        grafo.conectarVertices(felixUrestiGomez, coloniaObrera, 120, 29);
        grafo.conectarVertices(coloniaObrera, santaLucia, 60, 36);
        grafo.conectarVertices(santaLucia, generalIZaragoza, 120, 58);
        grafo.conectarVertices(generalIZaragoza, padreMier, 120, 25);
        grafo.conectarVertices(padreMier, fundadores, 60, 25);
        grafo.conectarVertices(fundadores, alameda, 60, 25);
        grafo.conectarVertices(alameda, cuauhtemoc, 120, 46);
        grafo.conectarVertices(cuauhtemoc, generalAnaya, 120, 54);
        grafo.conectarVertices(generalAnaya, regina, 60, 59);
        grafo.conectarVertices(regina, ninosHeroes, 120, 48);
        grafo.conectarVertices(ninosHeroes, universidad, 120, 40);
        grafo.conectarVertices(universidad, anahuac, 180, 84);
        grafo.conectarVertices(anahuac, sanNicolas, 120, 68);
        grafo.conectarVertices(sanNicolas, santiagoTapia, 120, 34);
        grafo.conectarVertices(santiagoTapia, sendero, 60, 51);
        grafo.conectarVertices(talleres, sanBernabe, 120, 65);
        grafo.conectarVertices(sanBernabe, unidadModelo, 120, 46);
        grafo.conectarVertices(unidadModelo, aztlan, 120, 61);
        grafo.conectarVertices(aztlan, penitenciaria, 120, 50);
        grafo.conectarVertices(penitenciaria, alfonsoReyes, 120, 39);
        grafo.conectarVertices(alfonsoReyes, mitras, 120, 50);
        grafo.conectarVertices(mitras, simonBolivar, 120, 38);
        grafo.conectarVertices(simonBolivar, hospital, 120, 35);
        grafo.conectarVertices(hospital, edison, 120, 55);
        grafo.conectarVertices(edison, central, 120, 42);
        grafo.conectarVertices(central, cuauhtemoc, 120, 35);
        grafo.conectarVertices(cuauhtemoc, delGolfo, 120, 48);
        grafo.conectarVertices(delGolfo, felixUrestiGomez, 120, 45);
        grafo.conectarVertices(felixUrestiGomez, parqueFundadora, 120, 58);
        grafo.conectarVertices(parqueFundadora, yGriega, 120, 62);
        grafo.conectarVertices(yGriega, eloyCavazos, 120, 74);
        grafo.conectarVertices(eloyCavazos, lerdoDeTejada, 120, 54);
        grafo.conectarVertices(lerdoDeTejada, exposicion, 120, 31);
        System.out.println(calcular(grafo,losAngeles,santiagoTapia));

    }

}
