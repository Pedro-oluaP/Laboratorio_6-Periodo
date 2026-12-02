package banco.modelo;

/**
 * MODELO: representa o cliente (titular) de uma ou mais contas.
 * Atributos privados, acessados por getters e setters (encapsulamento).
 *
 * Aluno: NOME DO ALUNO
 */
public class Cliente {

    private String nome;
    private String cpf; // guardado somente com os 11 dígitos

    public Cliente(String nome, String cpf) {
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    /** CPF no formato 000.000.000-00 para exibição. */
    public String getCpfFormatado() {
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    /** Texto exibido automaticamente nos JComboBox. */
    @Override
    public String toString() {
        return nome + " (" + getCpfFormatado() + ")";
    }
}
