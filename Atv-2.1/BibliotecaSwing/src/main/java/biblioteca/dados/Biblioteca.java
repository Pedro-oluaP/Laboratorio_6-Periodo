package biblioteca.dados;

import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.Livro;
import biblioteca.modelo.Membro;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Armazena TODOS os dados do sistema em memória, usando ArrayList.
 *
 * Esta classe é um "Singleton": existe uma única instância, compartilhada
 * por todas as telas. Assim, um livro cadastrado na tela de Livros aparece
 * automaticamente na tela de Empréstimos.
 *
 * Os dados duram apenas enquanto o programa está aberto (não há banco).
 */
public class Biblioteca {

    private static final Biblioteca INSTANCIA = new Biblioteca();

    // Listas que guardam os registros durante a execução
    private final ArrayList<Livro> livros = new ArrayList<>();
    private final ArrayList<Membro> membros = new ArrayList<>();
    private final ArrayList<Emprestimo> emprestimos = new ArrayList<>();

    // Contadores para gerar IDs sequenciais
    private int proximoIdLivro = 1;
    private int proximoIdMembro = 1;
    private int proximoIdEmprestimo = 1;

    private Biblioteca() {
        // construtor privado: ninguém além da própria classe cria instâncias
    }

    public static Biblioteca getInstancia() {
        return INSTANCIA;
    }

    // ---------------------------------------------------------------
    // LIVROS
    // ---------------------------------------------------------------

    public Livro cadastrarLivro(String titulo, String autor, int ano) {
        Livro livro = new Livro(proximoIdLivro++, titulo, autor, ano);
        livros.add(livro);
        return livro;
    }

    /**
     * Remove um livro. Não permite remover se ele estiver emprestado.
     * @return true se removeu, false se não foi possível
     */
    public boolean removerLivro(Livro livro) {
        if (!livro.isDisponivel()) {
            return false;
        }
        return livros.remove(livro);
    }

    public ArrayList<Livro> getLivros() {
        return livros;
    }

    /** Devolve somente os livros que estão na estante (para o combo de empréstimo). */
    public ArrayList<Livro> getLivrosDisponiveis() {
        ArrayList<Livro> disponiveis = new ArrayList<>();
        for (Livro l : livros) {
            if (l.isDisponivel()) {
                disponiveis.add(l);
            }
        }
        return disponiveis;
    }

    // ---------------------------------------------------------------
    // MEMBROS
    // ---------------------------------------------------------------

    public Membro cadastrarMembro(String nome, String email) {
        Membro membro = new Membro(proximoIdMembro++, nome, email);
        membros.add(membro);
        return membro;
    }

    /**
     * Remove um membro. Não permite remover se ele tiver livro emprestado.
     * @return true se removeu, false se não foi possível
     */
    public boolean removerMembro(Membro membro) {
        for (Emprestimo e : emprestimos) {
            if (e.isAtivo() && e.getMembro() == membro) {
                return false;
            }
        }
        return membros.remove(membro);
    }

    public ArrayList<Membro> getMembros() {
        return membros;
    }

    // ---------------------------------------------------------------
    // EMPRÉSTIMOS
    // ---------------------------------------------------------------

    /**
     * Registra um empréstimo e marca o livro como indisponível.
     * @param dias prazo em dias para devolução
     */
    public Emprestimo registrarEmprestimo(Livro livro, Membro membro, int dias) {
        LocalDate hoje = LocalDate.now();
        Emprestimo e = new Emprestimo(proximoIdEmprestimo++, livro, membro,
                hoje, hoje.plusDays(dias));
        livro.setDisponivel(false); // o livro sai da estante
        emprestimos.add(e);
        return e;
    }

    /** Registra a devolução: grava a data e libera o livro novamente. */
    public void devolver(Emprestimo emprestimo) {
        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.getLivro().setDisponivel(true);
    }

    public ArrayList<Emprestimo> getEmprestimos() {
        return emprestimos;
    }
}
