package biblioteca.model;

/** Projeção de empréstimo para a JTable, com os nomes obtidos por JOIN. */
public class Emprestimo {
    private int id;
    private int livroId;
    private int membroId;
    private String tituloLivro;
    private String nomeMembro;
    private String dataInicio;
    private String dataFim;

    public Emprestimo(int id, int livroId, int membroId, String tituloLivro,
                      String nomeMembro, String dataInicio, String dataFim) {
        this.id = id; this.livroId = livroId; this.membroId = membroId;
        this.tituloLivro = tituloLivro; this.nomeMembro = nomeMembro;
        this.dataInicio = dataInicio; this.dataFim = dataFim;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getLivroId() { return livroId; }
    public void setLivroId(int livroId) { this.livroId = livroId; }
    public int getMembroId() { return membroId; }
    public void setMembroId(int membroId) { this.membroId = membroId; }
    public String getTituloLivro() { return tituloLivro; }
    public void setTituloLivro(String tituloLivro) { this.tituloLivro = tituloLivro; }
    public String getNomeMembro() { return nomeMembro; }
    public void setNomeMembro(String nomeMembro) { this.nomeMembro = nomeMembro; }
    public String getDataInicio() { return dataInicio; }
    public void setDataInicio(String dataInicio) { this.dataInicio = dataInicio; }
    public String getDataFim() { return dataFim; }
    public void setDataFim(String dataFim) { this.dataFim = dataFim; }
    public boolean isAtivo() { return dataFim == null || dataFim.isBlank(); }
    public String getSituacao() { return isAtivo() ? "ATIVO" : "FINALIZADO"; }
}
