package cl.duoc.inmobiliaria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // se usa Launcher para evitar problemas con javafx en algunos jdk
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/inmobiliaria/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Inmobiliaria Horizonte");
        stage.setScene(scene);
        stage.show();
    }
}
