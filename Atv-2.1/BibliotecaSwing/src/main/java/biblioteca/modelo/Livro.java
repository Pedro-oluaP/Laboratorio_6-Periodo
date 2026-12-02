package biblioteca.modelo;

/**
 * Classe de MODELO que representa um livro do acervo.
 *
 * Todos os atributos são privados (encapsulamento): o acesso externo
 * é feito somente pelos getters e setters.
 */
public class Livro {

    private int id;
    private String titulo;
    private String autor;
    private int ano;
    // true = está na estante; false = está emprestado no momento
    private boolean disponivel;

    public Livro(int id, String titulo, String autor, int ano) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.disponivel = true; // todo livro novo começa disponível
    }

    // ---------- getters e setters ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    /** Texto exibido automaticamente nos JComboBox das telas. */
    @Override
    public String toString() {
        return id + " - " + titulo + " (" + autor + ")";
    }
}
