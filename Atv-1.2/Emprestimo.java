import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Representa o empréstimo de um livro para um membro.
 */
public class Emprestimo {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final double MULTA_POR_DIA = 1.50;

    private Livro livro;
    private Membro membro;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;

    public Emprestimo(Livro livro, Membro membro, LocalDate dataEmprestimo) {
        this.livro = livro;
        this.membro = membro;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataEmprestimo.plusDays(membro.getPrazoDias());
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public void registrarDevolucao(LocalDate data) {
        this.dataDevolucao = data;
    }

    // Calcula a multa pelos dias de atraso em relação à data informada
    public double calcularMulta(LocalDate dataReferencia) {
        long diasAtraso = ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataReferencia);
        return diasAtraso > 0 ? diasAtraso * MULTA_POR_DIA : 0.0;
    }

    @Override
    public String toString() {
        String situacao = isAtivo()
                ? "Em andamento"
                : "Devolvido em " + dataDevolucao.format(FORMATO);
        return "\"" + livro.getTitulo() + "\" -> " + membro.getNome()
                + " | Emprestado em " + dataEmprestimo.format(FORMATO)
                + " | Devolução prevista: " + dataPrevistaDevolucao.format(FORMATO)
                + " | " + situacao;
    }
}
