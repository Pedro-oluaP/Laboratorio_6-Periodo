package biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidade responsável pelo empréstimo. Mapeia a tabela membro criada na
 * primeira etapa, evitando criar uma segunda tabela de pessoas/usuários.
 */
@Entity
@Table(name = "membro")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nome", nullable = false, length = 200)
    private String nome;

    @Column(name = "matricula", nullable = false, length = 50, unique = true)
    private String matricula;

    @Column(name = "contato", length = 100)
    private String contato;

    protected Usuario() { }

    public Usuario(String nome, String matricula, String contato) {
        this.nome = nome; this.matricula = matricula; this.contato = contato;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public Membro toMembro() { return new Membro(id == null ? 0 : id, nome, matricula, contato); }
}
