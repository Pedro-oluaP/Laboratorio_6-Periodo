package cadastro;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

/**
 * Controlador da versão FXML do formulário (formulario.fxml).
 * Os campos marcados com @FXML são ligados aos componentes do arquivo
 * .fxml pelo atributo fx:id.
 */
public class FormularioController {

    @FXML private TextField txtCpf;
    @FXML private TextField txtNome;
    @FXML private TextField txtEndereco;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbCargo;
    @FXML private Button btnImprimir;

    /** Chamado automaticamente pelo JavaFX depois de carregar o .fxml. */
    @FXML
    private void initialize() {
        cmbEstado.setItems(DadosFormulario.estados());
        cmbCargo.setItems(DadosFormulario.cargos());

        // expressão lambda no evento do botão
        btnImprimir.setOnAction(evento -> DadosFormulario.exibir(
                txtCpf.getText(),
                txtNome.getText(),
                txtEndereco.getText(),
                cmbEstado.getValue(),
                cmbCargo.getValue()));
    }
}
