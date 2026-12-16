package cl.duoc.estim;
//Construye y abre la ventana estim
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
/**Configura el escenario principal,FXML aplica las dimensiones y hojas de estilo de la ventana.
 */
public class HelloApplication extends Application {
    //Metodo que javafx corre la aplicacion
    @Override          //Recibe stage osea el marco
    public void start(Stage stage) throws IOException {
        //Busca y lee el archivo tienda-view.fxml y con el controller les da vida
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("view/tienda-view.fxml"));
        //Carga todo lo visual fxml entre 1150 ancho con 720 alto
        Scene scene = new Scene(fxmlLoader.load(), 1150, 720);
        //Pone arriba el texto
        stage.setTitle("Estim - Tienda Digital");
        //Coloca la escena dentro de stage
        stage.setScene(scene);
        //Hace visible la ventana
        stage.show();
    }

}
//Es el puente que toma el view, lo mete dentro de 1150x720
//y lo muestra al ejecutarlo