import java.util.ArrayList;
import java.util.List;

/**
 * Membro da biblioteca. Cada tipo de membro define seus próprios limites
 * (polimorfismo através dos métodos abstratos).
 */
public abstract class Membro extends Pessoa {

    private int id;
    private List<Emprestimo> emprestimosAtivos;

    public Membro(int id, String nome, String email) {
        super(nome, email);
        this.id = id;
        this.emprestimosAtivos = new ArrayList<>();
    }

    // Quantidade máxima de livros que o membro pode ter emprestados
    public abstract int getLimiteEmprestimos();

    // Prazo de devolução, em dias
    public abstract int getPrazoDias();

    public abstract String getTipo();

    public int getId() {
        return id;
    }

    public List<Emprestimo> getEmprestimosAtivos() {
        return emprestimosAtivos;
    }

    public boolean podeEmprestar() {
        return emprestimosAtivos.size() < getLimiteEmprestimos();
    }

    public void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimosAtivos.add(emprestimo);
    }

    public void removerEmprestimo(Emprestimo emprestimo) {
        emprestimosAtivos.remove(emprestimo);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + getNome() + " (" + getTipo() + ")"
                + " - " + getEmail()
                + " - Empréstimos ativos: " + emprestimosAtivos.size()
                + "/" + getLimiteEmprestimos();
    }
}
