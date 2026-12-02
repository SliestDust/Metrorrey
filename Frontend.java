package Metrorrey;

import java.io.FileInputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.control.CheckBox;
import javafx.util.Pair;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class Frontend {

	// ---------- elementos del FXML (los fx:id tienen que llamarse igual) ----------
	@FXML private TextField Origen;
	@FXML private TextField Destino;
	@FXML private TextField Hora;
	@FXML private TextField Minutos;
	@FXML private DatePicker fecha;
	@FXML private Button Buscar;
	@FXML private MenuItem NegroyGris;
	@FXML private MenuItem NegroyNaranja;
	@FXML private MenuItem AzulyMorado;
	@FXML private MenuItem BlancoyGris;
	@FXML private MenuItem BlancoyAzul;
	@FXML private MenuItem BanderaMexico;
	@FXML private MenuItem PesoMexicano;     // menú Ajustes > Divisa
	@FXML private MenuItem Dolar;            // menú Ajustes > Divisa
	@FXML private Group Mapa;                // el Group del Mapa
	@FXML private CheckBox MovilidadReducida;
	@FXML private CheckBox MenosTransbordo;  //
	@FXML private VBox ResultadosVBox;       // el VBox (styleClass resultadosVBox) dentro del ScrollPane de resultados

	// ---------- datos ----------
	private ArrayList<String> estaciones = new ArrayList<>(); // se leen de Estaciones.csv

	// true mientras el programa escribe en un campo (para que no salga el autocompletar)
	private boolean poniendoTexto = false;

	private boolean movilidadReducida = false; // false por defecto, hasta que se clickee el boton
	private boolean menosTransbordo = false;
	// estilos (nombre y .css) SI AGREGAMOS MAS ESTILOS SOLO HAY QUE CAMBIAR ESTAS 2 LINEAS

	private String[] archivosCss = {"ONegroGris.css", "ONegroNaranja.css","OAzulMorado.css","CBlancoGris.css","CBlancoAzul.css","CMexico.css"};

	private String divisa = "MXN";
	private final double PESOS_POR_DOLAR = 18.0;  // tipo de cambio: cuántos pesos vale 1 dólar (hay que actualizarlo a mano)

	private Pane contenedorResultados;        // contenedor de tamaño fijo, se borra y se vuelve a crear en cada búsqueda
	private int contador = 0;                 // cuántos resultados hay ahora, para saber cuánto bajar en Y
	private final int MAX_RESULTADOS = 2;
	private final double ALTO = 250;           // alto de cada resultado, CAMBIAR SI NO GUSTAR
	private final double SEPARACION = 10;     // espacio entre un resultado y el siguiente, CAMBIAR SI NO GUSTAR

	// tramos del mapa: "estacionA|estacionB" (nombres limpiados) -> ids de los SVGPath que hay entre las dos
	private final Map<String, String[]> tramos = new HashMap<>();

	// Vars para Backend TEMPORAL CAMBIAR
	private Backend back;
	@FXML
	public void initialize() {

		cargarEstaciones();
		cargarTramos();

		//fecha.setValue(LocalDate.now());

		activarAutocompletar(Origen);
		activarAutocompletar(Destino);

		Buscar.setDisable(true); // el botón Buscar solo se activa si los datos están bien
		Origen.textProperty().addListener((obs, antes, ahora) -> revisarBoton());
		Destino.textProperty().addListener((obs, antes, ahora) -> revisarBoton());
		Buscar.setOnAction(e -> alBuscar());
		MovilidadReducida.setOnAction(e -> movilidadReducida = !movilidadReducida); // click: true -> false, o viceversa
		MenosTransbordo.setOnAction(e -> menosTransbordo = !menosTransbordo); // click: true -> false, o viceversa
		if (Mapa != null) {
			prepararMapa();
		}
		prepararEstilos();
		prepararDivisa();

		// Temporal hasta saber donde poner, creacion del Backend para llamadas posteriores CAMBIAR
		back = new Backend();
	}

	//  Leer las estaciones del csv

	private void cargarEstaciones() {
		try (FileInputStream fis = new FileInputStream("tablas/Estaciones.csv");
				Scanner sc = new Scanner(fis, "ISO-8859-1")) {

			sc.nextLine(); // se salta las cabeceras
			sc.useDelimiter("[;\n]");

			while (sc.hasNext()) {
				String name = sc.next().trim();
				sc.next();
				sc.next();
				sc.next();

				if (!estaciones.contains(name)) {
					estaciones.add(name);
				}
			}
		} catch (Exception e) {
			System.out.println("No se pudo leer Estaciones.csv: " + e.getMessage());
		}
	}

	//  Autocompletar

	private void activarAutocompletar(TextField campo) {
		ContextMenu menu = new ContextMenu();

		campo.textProperty().addListener((obs, antes, ahora) -> { // "vigilar" si el texto en campo cambia

			if (poniendoTexto || !campo.isFocused()) { // si el texto lo puso el programa o el campo no está seleccionado -> salimo
				return;
			}
			menu.getItems().clear();
			if (limpiar(ahora).isEmpty()) { // si el texto esta vacio -> salimos
				menu.hide();
				return;
			}
			// buscar las estaciones que contienen lo escrito (máximo 6) 6 por los loles XD, se puede cambiar, borrar esto despues
			int cuantas = 0;
			for (String name : estaciones) {
				if (limpiar(name).contains(limpiar(ahora)) && cuantas < 6) {
					MenuItem opcion = new MenuItem(name);
					opcion.setOnAction(e -> escribir(campo, name)); // escribimos en campo
					menu.getItems().add(opcion);
					cuantas++;
				}
			}
			if (cuantas == 0) {
				menu.hide(); // si no hay ninguna, escondo el menu
			} else {
				menu.show(campo, Side.BOTTOM, 0, 0);
			}
		});
		campo.focusedProperty().addListener((obs, antes, ahora) -> {
			if (!ahora) {
				menu.hide(); // si el campo pierde el cursor, se esconde el menu
			}
		});
	}

	private void prepararMapa() { //  Mapaa: zoom con la rueda y clic en las estaciones
		// la rueda se escucha en el contenedor del Mapaa
		Node contenedor = Mapa.getParent();
		contenedor.addEventFilter(ScrollEvent.SCROLL, e -> {
			double factor = 1.1;
			if (e.getDeltaY() < 0) {
				factor = 1 / 1.1;
			}
			hacerZoom(factor);
			e.consume();   // para que el ScrollPane no se mueva con la rueda
		});
		activarEstaciones(Mapa); // poner el clic en cada estación del Mapaa
	}

	private void hacerZoom(double factor) {
		double nuevo = Mapa.getScaleX() * factor;
		if (nuevo < 0.5 || nuevo > 3) {
			return;
		}
		Mapa.setScaleX(nuevo);
		Mapa.setScaleY(nuevo);

		// el contenedor crece con el zoom para que salgan las barras de desplazamiento
		if (Mapa.getParent() instanceof Region) {
			Region contenedor = (Region) Mapa.getParent();
			double ancho = Mapa.getLayoutBounds().getWidth() * nuevo;
			double alto = Mapa.getLayoutBounds().getHeight() * nuevo;
			contenedor.setMinSize(ancho, alto);
		}
	}

	// recorre todo el Mapaa y pone clic en los círculos (fx:id "Estacion_...") y en los textos con nombre
	private void activarEstaciones(Node nodo) {
		String texto = null;
		if (nodo.getId() != null && nodo.getId().startsWith("Estacion_")) { // Comprueba si el nodo tiene fx:id y si empieza por Estacion_
			// "Estacion_SanBernabe" -> "SanBernabe" ("__" es la ñ en Estacion_Ni__osHeroes)
			texto = nodo.getId().substring(9).replace("__", "ñ"); // saltamos "estacion_" (nos quedamos solo con el nombre) y reemplzamos __ por ñ
		} else if (nodo instanceof Text) {
			texto = ((Text) nodo).getText();
		}

		String name = buscarNombre(texto);
		if (name != null) {
			nodo.setCursor(Cursor.HAND);
			nodo.setOnMouseClicked(e -> clicEnEstacion(name));
		}

		// seguir buscando dentro de los grupos
		if (nodo instanceof Parent) {
			for (Node hijo : ((Parent) nodo).getChildrenUnmodifiable()) {
				activarEstaciones(hijo);
			}
		}
	}

	private void clicEnEstacion(String name) {
		if (Origen.getText().isEmpty()) {
			escribir(Origen, name);
		} else {
			escribir(Destino, name);
		}
	}
	// lee las horas, valor por defecto es 00:00
	private int leeHoras() {
		if (Hora.getText().isEmpty() || Integer.parseInt(Hora.getText()) >23) {
			return 0;
		}
		else {
			return Integer.parseInt(Hora.getText());
		}
	}
	//lee minutos, quizas se puede hacer una funcion auxiliar(Textfield, 59 o 23)
	private int leeMinutos() {
		if (Minutos.getText().isEmpty() || Integer.parseInt(Minutos.getText()) >59) {
			return 0;
		}
		else {
			return Integer.parseInt(Minutos.getText());
		}
	}

	//---PARTE_ESTILOS---

	private void prepararEstilos() {
		MenuItem[] temas = {NegroyGris, NegroyNaranja, AzulyMorado, BlancoyGris, BlancoyAzul, BanderaMexico	};; //nombres de fxid
		for(int i=0; i<temas.length;i++) {
			if(temas[i]!=null	) {
				String css= archivosCss[i];
				temas[i].setOnAction(e -> cambiarEstilo(css));
			}
		}


	}

	private void cambiarEstilo(String css) {
		Scene escena = Buscar.getScene();

		escena.getStylesheets().clear();
		escena.getStylesheets().add(getClass().getResource(css).toExternalForm());
	}

	//---PARTE_DIVISA---

	private void prepararDivisa() {
		if (PesoMexicano != null) {
			PesoMexicano.setOnAction(e -> cambiarDivisa("MXN"));
		}
		if (Dolar != null) {
			Dolar.setOnAction(e -> cambiarDivisa("USD"));
		}
		marcarDivisa();
	}

	private void cambiarDivisa(String nueva) {
		divisa = nueva;
		marcarDivisa();
		// aquí se actualizarán los precios que se estén mostrando (todavía no hay ninguno)
		// FALTA HACER
	}

	// pone una palomita delante de la divisa elegida en el menú
	private void marcarDivisa() {
		if (PesoMexicano != null) {
			PesoMexicano.setText(divisa.equals("MXN") ? "✓ Peso Mexicano" : "Peso Mexicano");
		}
		if (Dolar != null) {
			Dolar.setText(divisa.equals("USD") ? "✓ Dolar" : "Dolar");
		}
	}

	// recibe un precio en pesos (como lo dará el backend) y devuelve el texto en la divisa elegida
	public String formatearPrecio(double pesos) {
		if (divisa.equals("USD")) {
			return String.format(Locale.US, "US$ %.2f", pesos / PESOS_POR_DOLAR);
		}
		return String.format(Locale.US, "$ %.2f MXN", pesos);
	}

	// quita el contenedor de la búsqueda anterior (si existe) y crea uno nuevo de tamaño fijo
	private void nuevaBusqueda() {
		if (Mapa != null) {
			quitarResaltado(Mapa); // quita la ruta resaltada de la búsqueda anterior
		}
		if (contenedorResultados != null) {
			ResultadosVBox.getChildren().remove(contenedorResultados);
		}
		double alto = MAX_RESULTADOS * ALTO + (MAX_RESULTADOS - 1) * SEPARACION;
		contenedorResultados = new Pane(); // Pane y no VBox: un VBox coloca solo, y así el contador sí sirve para la posición
		contenedorResultados.setMinHeight(alto);
		contenedorResultados.setPrefHeight(alto);
		contenedorResultados.setMaxHeight(alto);
		ResultadosVBox.getChildren().add(contenedorResultados);
		contador = 0;
	}

	//---GESTION_DE_RESULTADOS--- (sujeto a cambios)

	// añade un resultado debajo del anterior
	private void agregarResultado(String titulo, String detalle) {
		if (contenedorResultados == null || contador >= MAX_RESULTADOS) {
			return;
		}

		VBox tarjeta = new VBox(4, new Label(titulo), new Label(detalle));
		tarjeta.prefWidthProperty().bind(contenedorResultados.widthProperty()); // ocupa todo el ancho
		tarjeta.setPrefHeight(ALTO);
		tarjeta.setLayoutY(contador * (ALTO + SEPARACION)); // el contador dice cuánto hay que bajar en Y

		tarjeta.getStyleClass().add("resultadosVBox");

		for (Node n : tarjeta.getChildren()) {
			n.getStyleClass().add("resultadoTextoIntroOrigyDest"); // el mismo estilo del texto de resultados
		}

		contenedorResultados.getChildren().add(tarjeta);
		contador++;
	}

	// el backend da el tiempo en segundos: 750 -> "12 min 30 s"
	private String formatearTiempo(int segundos) {
		if (segundos % 60 == 0) {
			return segundos / 60 + " min";
		}
		return segundos / 60 + " min " + segundos % 60 + " s";
	}

	//---RESALTAR_RUTA_EN_EL_MAPA---

	// une dos estaciones (por nombre limpiado) con los ids de los SVGPath que hay entre ellas
	private void tramo(String a, String b, String... ids) {
		tramos.put(a + "|" + b, ids);
		tramos.put(b + "|" + a, ids); // vale en los dos sentidos
	}

	// las claves son limpiar(nombre de la estacion). Si agregamos estaciones o tramos nuevos, se agregan aqui
	private void cargarTramos() {
		// Linea 1
		tramo("talleres", "sanbernabe", "talleres-bernabe");
		tramo("sanbernabe", "unidadmodelo", "bernabe-unidad");
		tramo("unidadmodelo", "aztlan", "unidad-aztlan");
		tramo("aztlan", "penitenciaria", "aztlan-peniteniana1", "aztlan-peniteniana2");
		tramo("penitenciaria", "alfonsoreyes", "peniteniana-alfonso");
		tramo("alfonsoreyes", "mitras", "alfonso-mitras");
		tramo("mitras", "simonbolivar", "mitras-simon");
		tramo("simonbolivar", "hospital", "simon-hospital");
		tramo("hospital", "edison", "hospital-edison1", "hospital-edison2", "hospital-edison3");
		tramo("edison", "central", "edison-central");
		tramo("central", "cuauhtemoc", "central-cuahtemoc");
		tramo("cuauhtemoc", "delgolfo", "cuahtemoc-golfo");
		tramo("delgolfo", "felixurestigomez", "golfo-felix");
		tramo("felixurestigomez", "parquefundidora", "felix-parque");
		tramo("parquefundidora", "ygriega", "parque-y");
		tramo("ygriega", "eloycavazos", "y-eloy1", "y-eloy2", "y-eloy3");
		tramo("eloycavazos", "lerdodetejada", "eloy-lerdo");
		tramo("lerdodetejada", "exposicion", "lerdo-expo");

		// Linea 2
		tramo("sendero", "santiagotapia", "path5106");
		tramo("santiagotapia", "sannicolas", "path11");
		tramo("sannicolas", "anahuac", "path12");
		tramo("anahuac", "universidad", "path13");
		tramo("universidad", "ninosheroes", "path14");
		tramo("ninosheroes", "regina", "path15", "path16", "path17");
		tramo("regina", "generalanaya", "path18");
		tramo("generalanaya", "cuauhtemoc", "path19");
		tramo("cuauhtemoc", "alameda", "path20");
		tramo("alameda", "fundadores", "path21");
		tramo("fundadores", "padremier", "path22", "path23", "path24");
		tramo("padremier", "generalizaragoza", "path25");

		// Linea 3
		tramo("generalizaragoza", "santalucia", "path10", "path9", "path8");
		tramo("santalucia", "coloniaobrera", "path7");
		tramo("coloniaobrera", "felixurestigomez", "path6");
		tramo("felixurestigomez", "metalurgicos", "path5");
		tramo("metalurgicos", "coloniamoderna", "path4", "path3");
		tramo("coloniamoderna", "ruizcortines", "path2");
		tramo("ruizcortines", "losangeles", "path1");
		tramo("losangeles", "hospitalmetropolitano", "linea3");
	}

	// resalta en el mapa las estaciones y los tramos por los que pasa la ruta
	private void resaltarRuta(ArrayList<Nodo> ruta) {
		if (Mapa == null) {
			return;
		}
		Set<String> estacionesActivas = new HashSet<>();
		Set<String> tramosActivos = new HashSet<>();

		for (int i = 0; i < ruta.size(); i++) {
			String a = limpiar(ruta.get(i).getEstacion().getNombre());
			estacionesActivas.add(a);

			if (i + 1 < ruta.size()) {
				String b = limpiar(ruta.get(i + 1).getEstacion().getNombre());
				if (a.equals(b)) {
					continue; // transbordo: misma estacion, otra linea, no hay tramo que pintar
				}
				String[] ids = tramos.get(a + "|" + b);
				if (ids == null) {
					System.out.println("Sin tramo en el mapa: " + a + " -> " + b); // ayuda a detectar nombres que no coinciden
				} else {
					for (String id : ids) {
						tramosActivos.add(id);
					}
				}
			}
		}
		pintar(Mapa, estacionesActivas, tramosActivos);
	}

	// recorre el mapa: estaciones y tramos de la ruta -> "Activa", el resto -> "Inactiva"
	private void pintar(Node nodo, Set<String> estacionesActivas, Set<String> tramosActivos) {
		String id = nodo.getId();

		if (id != null && id.startsWith("Estacion_")) {
			String name = limpiar(id.substring(9).replace("__", "ñ"));
			marcar(nodo, estacionesActivas.contains(name), "estacionActiva", "estacionInactiva");

		} else if (nodo instanceof SVGPath && esTramo(nodo)) {
			marcar(nodo, tramosActivos.contains(id), "rutaActiva", "rutaInactiva");
		}

		if (nodo instanceof Parent) {
			for (Node hijo : ((Parent) nodo).getChildrenUnmodifiable()) {
				pintar(hijo, estacionesActivas, tramosActivos);
			}
		}
	}

	// solo los SVGPath dentro de los Group linea1/linea2/linea3 (no la leyenda ni las flechas)
	private boolean esTramo(Node nodo) {
		Parent p = nodo.getParent();
		return p != null && (p.getStyleClass().contains("linea1")
				|| p.getStyleClass().contains("linea2")
				|| p.getStyleClass().contains("linea3"));
	}

	private void marcar(Node nodo, boolean activo, String claseActiva, String claseInactiva) {
		nodo.getStyleClass().removeAll(claseActiva, claseInactiva);
		nodo.getStyleClass().add(activo ? claseActiva : claseInactiva);
	}

	// deja el mapa como estaba (sin ruta resaltada)
	private void quitarResaltado(Node nodo) {
		nodo.getStyleClass().removeAll("estacionActiva", "estacionInactiva", "rutaActiva", "rutaInactiva");
		if (nodo instanceof Parent) {
			for (Node hijo : ((Parent) nodo).getChildrenUnmodifiable()) {
				quitarResaltado(hijo);
			}
		}
	}

	//  Botón Buscar

	private void revisarBoton() {
		boolean OrigenBien = esValida(Origen.getText());
		boolean DestinoBien = esValida(Destino.getText());
		boolean distintos = !limpiar(Origen.getText()).equals(limpiar(Destino.getText()));
		Buscar.setDisable(!(OrigenBien && DestinoBien && distintos));
	}

	//-----METODOS_AUXILIARES-----

    private void alBuscar() {
		nuevaBusqueda(); // quita los resultados de la búsqueda anterior (y la ruta resaltada)

		try {
			Pair<Integer, ArrayList<Nodo>> resultado = back.calcularRutaYTiempo(getOrigen(), getDestino(), null, null);
			int segundos = resultado.getKey();          // tiempo total, en segundos
			int estacionesRuta = resultado.getValue().size(); // estaciones del recorrido
			ArrayList<Nodo> ruta =resultado.getValue();
			int i=0;
			String res="";
			String esta="";
			while (i < estacionesRuta) {
			esta = ruta.get(estacionesRuta-i-1).getEstacion().getNombre();
			if(res.isEmpty()){
				res = esta;
			}
			else if(i%2==1){
				res = res + "->" + esta + '\n' ;
			}
			else{
				res = res + "->" + esta ;
			}

			i++;
			}
		agregarResultado(res, formatearTiempo(segundos) + "  ·  " + estacionesRuta + " estaciones");
		resaltarRuta(ruta); // resalta la ruta en el mapa
		}

		catch (Exception e) {
			agregarResultado("No se encontró ninguna ruta", "");
		}
	}

	public String getOrigen() {
		return Origen.getText();
	}
	public String getDestino() {
		return Destino.getText();
	}
	public LocalDate getFecha() {
		return fecha.getValue();
	}
	public int getHora() {
		return leeHoras();
	}
	public int getMinutos() {
		return leeMinutos();
	}
	public boolean getMovilidad() {
		return movilidadReducida;
	}
	public boolean getMenosTransbordo() {
		return menosTransbordo;
	}

	private void escribir(TextField campo, String texto) {
		poniendoTexto = true;
		campo.setText(texto);
		campo.positionCaret(texto.length());
		poniendoTexto = false;
	}

	private String buscarNombre(String texto) {
		if (texto == null) {
			return null;
		}
		for (String name : estaciones) {
			if (limpiar(name).equals(limpiar(texto))) {
				return name;
			}
		}
		return null;
	}

	// una estación es válida si está en el csv (o si no se pudo leer el csv, si no está vacía)
	private boolean esValida(String texto) {
		if (estaciones.isEmpty()) {
			return !texto.trim().isEmpty();
		}
		return buscarNombre(texto) != null;
	}

	// simplifica nombres: "Félix U. Gómez" -> "felixugomez"
	private String limpiar(String texto) {
		String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return sinTildes.toLowerCase().replaceAll("[^a-z0-9]", "");
	}
}
		String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return sinTildes.toLowerCase().replaceAll("[^a-z0-9]", "");
	}
}
