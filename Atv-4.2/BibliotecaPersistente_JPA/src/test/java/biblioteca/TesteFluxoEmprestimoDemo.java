package biblioteca;

import biblioteca.dao.BibliotecaDAODemo;
import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Testa as regras de negócio da demonstração em memória, sem alegar teste do Hibernate/MySQL. */
class TesteFluxoEmprestimoDemo {
    @Test
    void emprestimoDeveReduzirDisponibilidadeEDevolucaoDeveRestaurar() {
        BibliotecaDAODemo dao = new BibliotecaDAODemo();
        Livro livro = dao.listarLivros().get(0);
        int disponivelInicial = livro.getQuantidadeDisponivel();
        dao.realizarEmprestimo(livro.getId(), 1, LocalDate.now(), LocalDate.now().plusDays(14));
        assertEquals(disponivelInicial - 1, dao.listarLivros().get(0).getQuantidadeDisponivel());
        Emprestimo emprestimo = dao.listarEmprestimos("Ativos").get(0);
        assertEquals("ATIVO", emprestimo.getSituacao());
        dao.encerrarEmprestimo(emprestimo.getId(), LocalDate.now());
        assertEquals(disponivelInicial, dao.listarLivros().get(0).getQuantidadeDisponivel());
        assertEquals("FINALIZADO", dao.listarEmprestimos("Finalizados").get(0).getSituacao());
    }

    @Test
    void naoDevePermitirQuantiaTotalMenorQueExemplaresEmprestados() {
        BibliotecaDAODemo dao = new BibliotecaDAODemo();
        Livro livro = dao.listarLivros().get(0);
        dao.realizarEmprestimo(livro.getId(), 1, LocalDate.now(), LocalDate.now().plusDays(7));
        assertThrows(IllegalArgumentException.class,
                () -> dao.atualizarLivro(livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getAno(), livro.getIsbn(), 0));
    }
}
