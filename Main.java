package application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			FXMLLoader app = new FXMLLoader(getClass().getResource("AplicacionIA.fxml"));
			Parent root = app.load();
			Scene escena = new Scene(root,1200,800);
//			escena.getStylesheets().add(getClass().getResource("application.css").toExternalForm());		//usar css por si scene builder no es suficiente
			primaryStage.setTitle("AplicacionTEST");
			primaryStage.setScene(escena);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
