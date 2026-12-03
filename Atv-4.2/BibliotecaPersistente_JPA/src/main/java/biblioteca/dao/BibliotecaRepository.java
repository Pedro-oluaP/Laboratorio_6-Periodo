package biblioteca.dao;

import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import java.time.LocalDate;
import java.util.List;

/** Contrato da camada de persistência. A interface gráfica depende apenas deste contrato. */
public interface BibliotecaRepository {
    boolean isDemo();
    String getTecnologia();

    List<Livro> listarLivros() throws Exception;
    List<Livro> listarLivrosDisponiveis() throws Exception;
    void inserirLivro(String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) throws Exception;
    void atualizarLivro(int id, String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) throws Exception;
    void excluirLivro(int id) throws Exception;

    List<Membro> listarMembros() throws Exception;
    void inserirMembro(String nome, String matricula, String contato) throws Exception;
    void atualizarMembro(int id, String nome, String matricula, String contato) throws Exception;
    void excluirMembro(int id) throws Exception;

    List<Emprestimo> listarEmprestimos(String filtro) throws Exception;
    void realizarEmprestimo(int livroId, int membroId, LocalDate dataInicio, LocalDate dataPrevista) throws Exception;
    void encerrarEmprestimo(int emprestimoId, LocalDate dataFim) throws Exception;
}
