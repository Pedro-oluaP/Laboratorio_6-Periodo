package cadastro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

/**
 * Classe de apoio com o que é comum às duas versões do formulário
 * (a feita 100% em código e a feita com FXML): as listas dos combos
 * e a janela de mensagem.
 */
public final class DadosFormulario {

    private DadosFormulario() {
        // classe utilitária: não deve ser instanciada
    }

    /** ObservableList com os estados que alimenta o ComboBox "Estado". */
    public static ObservableList<String> estados() {
        return FXCollections.observableArrayList(
                "Acre", "Alagoas", "Amapá", "Amazonas", "Bahia", "Ceará",
                "Distrito Federal", "Espírito Santo", "Goiás", "Maranhão",
                "Mato Grosso", "Mato Grosso do Sul", "Minas Gerais", "Pará",
                "Paraíba", "Paraná", "Pernambuco", "Piauí", "Rio de Janeiro",
                "Rio Grande do Norte", "Rio Grande do Sul", "Rondônia",
                "Roraima", "Santa Catarina", "São Paulo", "Sergipe", "Tocantins");
    }

    /** ObservableList com os cargos que alimenta o ComboBox "Cargo". */
    public static ObservableList<String> cargos() {
        return FXCollections.observableArrayList(
                "Analista de Sistemas", "Desenvolvedor", "Gerente de Marketing",
                "Gerente de Vendas", "Assistente Administrativo", "Contador",
                "Designer", "Diretor");
    }

    /**
     * Valida os campos e mostra o Alert com os dados (como na figura do enunciado).
     * Se algum campo estiver vazio, mostra um aviso no lugar.
     */
    public static void exibir(String cpf, String nome, String endereco,
                              String estado, String cargo) {
        boolean incompleto = cpf == null || cpf.isBlank()
                || nome == null || nome.isBlank()
                || endereco == null || endereco.isBlank()
                || estado == null || cargo == null;

        if (incompleto) {
            Alert aviso = new Alert(Alert.AlertType.WARNING);
            aviso.setTitle("Atenção");
            aviso.setHeaderText(null);
            aviso.setContentText("Preencha todos os campos antes de imprimir.");
            aviso.showAndWait();
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Mensagem");
        alerta.setHeaderText(null); // sem cabeçalho, igual à figura
        alerta.setContentText("Cpf: " + cpf.trim()
                + "\nNome: " + nome.trim()
                + "\nEndereço: " + endereco.trim()
                + "\nEstado: " + estado
                + "\nCargo: " + cargo);
        alerta.showAndWait();
    }
}
