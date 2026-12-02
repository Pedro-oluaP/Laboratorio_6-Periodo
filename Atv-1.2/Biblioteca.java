import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável por gerenciar livros, membros e empréstimos.
 */
public class Biblioteca {

    private String nome;
    private List<Livro> livros;
    private List<Membro> membros;
    private List<Emprestimo> emprestimos;

    public Biblioteca(String nome) {
        this.nome = nome;
        this.livros = new ArrayList<>();
        this.membros = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
    }

    public String getNome() {
        return nome;
    }

    // ---------- Livros ----------
    public void cadastrarLivro(Livro livro) throws BibliotecaException {
        if (buscarLivro(livro.getIsbn()) != null) {
            throw new BibliotecaException("Já existe um livro com o ISBN " + livro.getIsbn());
        }
        livros.add(livro);
    }

    public void removerLivro(String isbn) throws BibliotecaException {
        Livro livro = buscarLivroOuErro(isbn);
        if (!livro.isDisponivel()) {
            throw new BibliotecaException("Não é possível remover um livro emprestado.");
        }
        livros.remove(livro);
    }

    public Livro buscarLivro(String isbn) {
        for (Livro l : livros) {
            if (l.getIsbn().equals(isbn)) {
                return l;
            }
        }
        return null;
    }

    private Livro buscarLivroOuErro(String isbn) throws BibliotecaException {
        Livro livro = buscarLivro(isbn);
        if (livro == null) {
            throw new BibliotecaException("Livro não encontrado (ISBN " + isbn + ").");
        }
        return livro;
    }

    public List<Livro> buscarPorTitulo(String trecho) {
        List<Livro> resultado = new ArrayList<>();
        for (Livro l : livros) {
            if (l.getTitulo().toLowerCase().contains(trecho.toLowerCase())) {
                resultado.add(l);
            }
        }
        return resultado;
    }

    public List<Livro> listarDisponiveis() {
        List<Livro> resultado = new ArrayList<>();
        for (Livro l : livros) {
            if (l.isDisponivel()) {
                resultado.add(l);
            }
        }
        return resultado;
    }

    public List<Livro> getLivros() {
        return livros;
    }

    // ---------- Membros ----------
    public void cadastrarMembro(Membro membro) throws BibliotecaException {
        if (buscarMembro(membro.getId()) != null) {
            throw new BibliotecaException("Já existe um membro com o ID " + membro.getId());
        }
        membros.add(membro);
    }

    public void removerMembro(int id) throws BibliotecaException {
        Membro membro = buscarMembroOuErro(id);
        if (!membro.getEmprestimosAtivos().isEmpty()) {
            throw new BibliotecaException("O membro possui empréstimos ativos.");
        }
        membros.remove(membro);
    }

    public Membro buscarMembro(int id) {
        for (Membro m : membros) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    private Membro buscarMembroOuErro(int id) throws BibliotecaException {
        Membro membro = buscarMembro(id);
        if (membro == null) {
            throw new BibliotecaException("Membro não encontrado (ID " + id + ").");
        }
        return membro;
    }

    public List<Membro> getMembros() {
        return membros;
    }

    // ---------- Empréstimos ----------
    public Emprestimo emprestarLivro(String isbn, int idMembro, LocalDate data)
            throws BibliotecaException {
        Livro livro = buscarLivroOuErro(isbn);
        Membro membro = buscarMembroOuErro(idMembro);

        if (!livro.isDisponivel()) {
            throw new BibliotecaException("O livro \"" + livro.getTitulo() + "\" já está emprestado.");
        }
        if (!membro.podeEmprestar()) {
            throw new BibliotecaException(membro.getNome() + " atingiu o limite de "
                    + membro.getLimiteEmprestimos() + " empréstimos.");
        }

        Emprestimo emprestimo = new Emprestimo(livro, membro, data);
        livro.setDisponivel(false);
        membro.adicionarEmprestimo(emprestimo);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    /**
     * Registra a devolução e retorna o valor da multa (0 se não houver atraso).
     */
    public double devolverLivro(String isbn, LocalDate data) throws BibliotecaException {
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo() && e.getLivro().getIsbn().equals(isbn)) {
                e.registrarDevolucao(data);
                e.getLivro().setDisponivel(true);
                e.getMembro().removerEmprestimo(e);
                return e.calcularMulta(data);
            }
        }
        throw new BibliotecaException("Não há empréstimo ativo para o ISBN " + isbn + ".");
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> resultado = new ArrayList<>();
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo()) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public List<Emprestimo> getHistorico() {
        return emprestimos;
    }
}
