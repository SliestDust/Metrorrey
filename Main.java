package Metrorrey;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.*;
//import javafx.scene.layout.BorderPane;		//import por defecto


public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			FXMLLoader app = new FXMLLoader(getClass().getResource("AplicacionIA.fxml"));
			Parent root = app.load();
			Scene escena = new Scene(root,1920,1080);
			escena.getStylesheets().add(getClass().getResource("modoOmorado.css").toExternalForm());		//usar css por si scene builder no es suficiente
			primaryStage.setTitle("AplicacionTEST");
			primaryStage.setScene(escena);
			primaryStage.show();
			app.getController();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
