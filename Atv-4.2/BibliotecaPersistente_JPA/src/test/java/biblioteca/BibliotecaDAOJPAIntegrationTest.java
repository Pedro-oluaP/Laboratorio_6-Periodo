package biblioteca;

import biblioteca.dao.BibliotecaDAOJPA;
import biblioteca.dao.LivroDAOJPA;
import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.persistence.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Integração real JPA/Hibernate sobre H2 em memória; executada por mvn test. */
class BibliotecaDAOJPAIntegrationTest {
    private final BibliotecaDAOJPA dao = new BibliotecaDAOJPA();
    private final LivroDAOJPA livroDAO = new LivroDAOJPA();

    @BeforeAll static void configurarJPADeTeste() {
        System.setProperty("biblioteca.jpa.unit", "bibliotecaTestPU");
        System.setProperty("biblioteca.db.driver", "org.h2.Driver");
        System.setProperty("biblioteca.db.url", "jdbc:h2:mem:biblioteca_jpa;DB_CLOSE_DELAY=-1;MODE=MySQL");
        System.setProperty("biblioteca.db.user", "sa");
        System.setProperty("biblioteca.db.password", "");
        System.setProperty("biblioteca.hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        JpaUtil.getFactory();
    }

    @BeforeEach void limparBanco() {
        EntityManager em = JpaUtil.novoEntityManager();
        EntityTransaction tx = em.getTransaction(); tx.begin();
        em.createQuery("DELETE FROM Emprestimo").executeUpdate();
        em.createQuery("DELETE FROM Livro").executeUpdate();
        em.createQuery("DELETE FROM Usuario").executeUpdate();
        tx.commit(); em.close();
    }

    @AfterAll static void encerrarJPADeTeste() {
        JpaUtil.fechar();
        System.clearProperty("biblioteca.jpa.unit");
        System.clearProperty("biblioteca.db.driver");
        System.clearProperty("biblioteca.db.url");
        System.clearProperty("biblioteca.db.user");
        System.clearProperty("biblioteca.db.password");
        System.clearProperty("biblioteca.hibernate.dialect");
    }

    @Test void crudLivroComEntityManagerEJpql() {
        dao.inserirLivro("Livro JPA", "Autor", 2024, "ISBN-TESTE", 2);
        Livro livro = dao.listarLivros().get(0);
        assertNotNull(livro.getId());
        assertEquals("Livro JPA", livroDAO.buscarPorId(livro.getId()).getTitulo());
        dao.atualizarLivro(livro.getId(), "Livro atualizado", "Autor 2", 2025, "ISBN-2", 4);
        assertEquals("Livro atualizado", dao.listarLivros().get(0).getTitulo());
        dao.excluirLivro(livro.getId());
        assertTrue(dao.listarLivros().isEmpty());
    }

    @Test void emprestimoEDevolucaoAtualizamQuantidadeDisponivel() {
        dao.inserirLivro("Livro de teste", "Autor", 2020, "ISBN-1", 2);
        dao.inserirMembro("Pessoa teste", "T-001", "teste@email.com");
        Livro livro = dao.listarLivros().get(0);
        int membroId = dao.listarMembros().get(0).getId();

        dao.realizarEmprestimo(livro.getId(), membroId, LocalDate.now(), LocalDate.now().plusDays(14));
        assertEquals(1, dao.listarLivros().get(0).getQuantidadeDisponivel());
        Emprestimo ativo = dao.listarEmprestimos("Ativos").get(0);
        assertEquals("ATIVO", ativo.getSituacao());
        assertEquals("Livro de teste", ativo.getTituloLivro());

        dao.encerrarEmprestimo(ativo.getId(), LocalDate.now());
        assertEquals(2, dao.listarLivros().get(0).getQuantidadeDisponivel());
        assertEquals("FINALIZADO", dao.listarEmprestimos("Finalizados").get(0).getSituacao());
    }
}
