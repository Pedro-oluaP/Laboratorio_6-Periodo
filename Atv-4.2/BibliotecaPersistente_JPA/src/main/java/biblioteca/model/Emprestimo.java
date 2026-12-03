package biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Entidade JPA de empréstimo com relacionamentos para Livro e Usuario. */
@Entity
@Table(name = "emprestimo")
public class Emprestimo {
    public enum Situacao { ATIVO, FINALIZADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    // Usuario é a entidade de domínio; a coluna permanece membro_id por compatibilidade.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membro_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataEmprestimo;

    @Column(name = "data_prevista", nullable = false)
    private LocalDate dataPrevista;

    @Column(name = "data_fim")
    private LocalDate dataDevolucao;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false, length = 20)
    private Situacao situacao = Situacao.ATIVO;

    protected Emprestimo() { }

    public Emprestimo(Livro livro, Usuario usuario, LocalDate dataEmprestimo, LocalDate dataPrevista) {
        if (livro == null || usuario == null) throw new IllegalArgumentException("Livro e usuário são obrigatórios.");
        if (dataEmprestimo == null || dataPrevista == null || dataPrevista.isBefore(dataEmprestimo))
            throw new IllegalArgumentException("A previsão de devolução deve ser igual ou posterior à data do empréstimo.");
        this.livro = livro; this.usuario = usuario;
        this.dataEmprestimo = dataEmprestimo; this.dataPrevista = dataPrevista;
        this.situacao = Situacao.ATIVO;
    }

    /** Construtor de projeção usado pelo DAO JDBC legado. */
    public Emprestimo(int id, int livroId, int membroId, String tituloLivro, String nomeMembro,
                      String dataInicio, String dataPrevista, String dataFim, String situacao) {
        this.id = id;
        this.dataEmprestimo = parse(dataInicio);
        this.dataPrevista = parse(dataPrevista);
        this.dataDevolucao = parse(dataFim);
        this.situacao = "FINALIZADO".equalsIgnoreCase(situacao) ? Situacao.FINALIZADO : Situacao.ATIVO;
        // A projeção JDBC não materializa associações; getters de tela usam os campos auxiliares abaixo.
        this.livroIdView = livroId; this.membroIdView = membroId;
        this.tituloLivroView = tituloLivro; this.nomeMembroView = nomeMembro;
    }

    private transient Integer livroIdView;
    private transient Integer membroIdView;
    private transient String tituloLivroView;
    private transient String nomeMembroView;

    private static LocalDate parse(String value) { return value == null || value.isBlank() ? null : LocalDate.parse(value); }
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Livro getLivro() { return livro; }
    public void setLivro(Livro livro) { this.livro = livro; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public void setDataPrevista(LocalDate dataPrevista) { this.dataPrevista = dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao) { this.dataDevolucao = dataDevolucao; }
    public Situacao getSituacaoEnum() { return situacao; }
    public void setSituacaoEnum(Situacao situacao) { this.situacao = situacao; }

    // Métodos de leitura para as telas e para manter a compatibilidade com o DAO JDBC.
    public int getLivroId() { return livro != null ? livro.getId() : (livroIdView == null ? 0 : livroIdView); }
    public int getMembroId() { return usuario != null ? usuario.getId() : (membroIdView == null ? 0 : membroIdView); }
    public String getTituloLivro() { return livro != null ? livro.getTitulo() : tituloLivroView; }
    public String getNomeMembro() { return usuario != null ? usuario.getNome() : nomeMembroView; }
    public String getDataInicio() { return dataEmprestimo == null ? null : dataEmprestimo.toString(); }
    public String getDataPrevistaTexto() { return dataPrevista == null ? null : dataPrevista.toString(); }
    public String getDataFim() { return dataDevolucao == null ? null : dataDevolucao.toString(); }
    public boolean isAtivo() { return situacao == Situacao.ATIVO; }
    public String getSituacao() { return situacao == null ? "ATIVO" : situacao.name(); }
    public void finalizar(LocalDate data) {
        if (!isAtivo()) throw new IllegalStateException("Este empréstimo já foi finalizado.");
        if (data == null || data.isBefore(dataEmprestimo)) throw new IllegalArgumentException("A data de devolução não pode ser anterior ao empréstimo.");
        this.dataDevolucao = data; this.situacao = Situacao.FINALIZADO;
    }
}
