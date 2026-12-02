package biblioteca.modelo;

import java.time.LocalDate;

/**
 * Classe de MODELO que representa um empréstimo: liga um Membro a um Livro
 * em uma data, com prazo de devolução.
 */
public class Emprestimo {

    private int id;
    private Livro livro;
    private Membro membro;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;   // data limite para devolver
    private LocalDate dataDevolucao;  // null enquanto não foi devolvido

    public Emprestimo(int id, Livro livro, Membro membro,
                      LocalDate dataEmprestimo, LocalDate dataPrevista) {
        this.id = id;
        this.livro = livro;
        this.membro = membro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = null;
    }

    /** Um empréstimo está "ativo" enquanto não tem data de devolução. */
    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public void setMembro(Membro membro) {
        this.membro = membro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public void setDataPrevista(LocalDate dataPrevista) {
        this.dataPrevista = dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }
}
