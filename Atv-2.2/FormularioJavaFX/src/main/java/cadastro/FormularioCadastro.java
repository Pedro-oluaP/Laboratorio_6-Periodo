package cadastro;

import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * Formulário de Cadastro de Pessoa - versão principal, montada em código.
 *
 * Usa: Application, Stage, Scene, GridPane, Label, TextField, ComboBox,
 * Button, Alert (em DadosFormulario), ObservableList e expressão lambda.
 */
public class FormularioCadastro extends Application {

    @Override
    public void start(Stage stage) {

        // ---------- 1) criação dos componentes ----------
        Label lblCpf = new Label("Informe Cpf:");
        Label lblNome = new Label("Nome:");
        Label lblEndereco = new Label("Endereço:");
        Label lblEstado = new Label("Estado:");
        Label lblCargo = new Label("Cargo:");

        TextField txtCpf = new TextField();
        TextField txtNome = new TextField();
        TextField txtEndereco = new TextField();

        // ObservableList: lista "observável" que alimenta os ComboBox
        ObservableList<String> estados = DadosFormulario.estados();
        ObservableList<String> cargos = DadosFormulario.cargos();

        ComboBox<String> cmbEstado = new ComboBox<>(estados);
        ComboBox<String> cmbCargo = new ComboBox<>(cargos);
        cmbEstado.setPromptText("Selecione");
        cmbCargo.setPromptText("Selecione");

        Button btnImprimir = new Button("Imprimir Dados");

        // ---------- 2) criação do layout (GridPane) ----------
        // Os componentes são posicionados por linha/coluna da grade,
        // sem coordenadas em pixels.
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        grid.getStyleClass().add("form-grid"); // classe usada pelo arquivo .css

        grid.add(lblCpf, 0, 0);       // coluna 0, linha 0
        grid.add(txtCpf, 1, 0);
        grid.add(lblNome, 0, 1);
        grid.add(txtNome, 1, 1);
        grid.add(lblEndereco, 0, 2);
        grid.add(txtEndereco, 1, 2);
        grid.add(lblEstado, 0, 3);
        grid.add(cmbEstado, 1, 3);
        grid.add(lblCargo, 0, 4);
        grid.add(cmbCargo, 1, 4);
        grid.add(btnImprimir, 0, 5, 2, 1); // ocupa 2 colunas

        // Faz os combos ocuparem a mesma largura dos campos de texto
        cmbEstado.setMaxWidth(Double.MAX_VALUE);
        cmbCargo.setMaxWidth(Double.MAX_VALUE);

        // ---------- 3) configuração dos eventos (expressão lambda) ----------
        btnImprimir.setOnAction(evento -> DadosFormulario.exibir(
                txtCpf.getText(),
                txtNome.getText(),
                txtEndereco.getText(),
                cmbEstado.getValue(),
                cmbCargo.getValue()));

        // ---------- 4) criação da cena ----------
        Scene scene = new Scene(grid, 400, 340);
        scene.getStylesheets().add(
                getClass().getResource("/cadastro/estilo.css").toExternalForm());

        stage.setTitle("Formulário para cadastro de Pessoa");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
