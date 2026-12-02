package biblioteca.modelo;

/**
 * Classe de MODELO que representa um membro (usuário) da biblioteca.
 * Atributos privados + getters/setters = encapsulamento.
 */
public class Membro {

    private int id;
    private String nome;
    private String email;

    public Membro(int id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Texto exibido automaticamente nos JComboBox das telas. */
    @Override
    public String toString() {
        return id + " - " + nome;
    }
}
