package biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidade JPA Livro: mapeia diretamente a tabela livro. */
@Entity
@Table(name = "livro")
public class Livro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "titulo", nullable = false, length = 255)
    private String titulo;

    @Column(name = "autor", length = 200)
    private String autor;

    @Column(name = "ano")
    private Integer ano;

    @Column(name = "isbn", length = 50)
    private String isbn;

    @Column(name = "quantidade_total", nullable = false)
    private int quantidadeTotal = 1;

    @Column(name = "quantidade_disponivel", nullable = false)
    private int quantidadeDisponivel = 1;

    /** Obrigatório para o provedor JPA/Hibernate. */
    protected Livro() { }

    public Livro(String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) {
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.isbn = isbn;
        setQuantidadeTotalInicial(quantidadeTotal);
    }

    /** Construtor de compatibilidade usado pela implementação JDBC antiga. */
    public Livro(int id, String titulo, String autor, Integer ano, String isbn) {
        this(titulo, autor, ano, isbn, 1);
        this.id = id;
    }

    public Livro(int id, String titulo, String autor, Integer ano, String isbn,
                 int quantidadeTotal, int quantidadeDisponivel) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.isbn = isbn;
        this.quantidadeTotal = quantidadeTotal;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    private void setQuantidadeTotalInicial(int quantidade) {
        if (quantidade < 1) throw new IllegalArgumentException("A quantidade total deve ser pelo menos 1.");
        this.quantidadeTotal = quantidade;
        this.quantidadeDisponivel = quantidade;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public int getQuantidadeTotal() { return quantidadeTotal; }
    public int getQuantidadeDisponivel() { return quantidadeDisponivel; }

    /** Preserva a quantidade já emprestada ao editar o total do acervo. */
    public void atualizarQuantidadeTotal(int novoTotal) {
        if (novoTotal < 1) throw new IllegalArgumentException("A quantidade total deve ser pelo menos 1.");
        int emUso = quantidadeTotal - quantidadeDisponivel;
        if (novoTotal < emUso) {
            throw new IllegalArgumentException("O total não pode ser menor que a quantidade de exemplares emprestados (" + emUso + ").");
        }
        this.quantidadeTotal = novoTotal;
        this.quantidadeDisponivel = novoTotal - emUso;
    }

    public void registrarRetirada() {
        if (quantidadeDisponivel <= 0) throw new IllegalStateException("Não há exemplares disponíveis deste livro.");
        quantidadeDisponivel--;
    }

    public void registrarDevolucao() {
        if (quantidadeDisponivel >= quantidadeTotal) throw new IllegalStateException("A devolução excede a quantidade emprestada.");
        quantidadeDisponivel++;
    }

    @Override public String toString() { return id + " - " + titulo + " (" + quantidadeDisponivel + "/" + quantidadeTotal + ")"; }
}
