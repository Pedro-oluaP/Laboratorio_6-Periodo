package cadastro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * Versão alternativa: carrega o layout pronto do arquivo formulario.fxml.
 * Para executar esta versão: botão direito na classe > Run File (Shift+F6).
 */
public class FormularioFxmlApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        GridPane raiz = FXMLLoader.load(
                getClass().getResource("/cadastro/formulario.fxml"));

        stage.setTitle("Formulário para cadastro de Pessoa");
        stage.setScene(new Scene(raiz, 400, 340));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
