package biblioteca.dao;

import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.persistence.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.function.Function;

/** DAO específico de Livro. Todas as consultas são JPQL e usam EntityManager. */
public class LivroDAOJPA {
    public Livro salvar(Livro livro) {
        return transacao(em -> { em.persist(livro); return livro; });
    }

    public List<Livro> listarTodos() {
        return consulta(em -> em.createQuery("SELECT l FROM Livro l ORDER BY l.id", Livro.class).getResultList());
    }

    public List<Livro> listarDisponiveis() {
        return consulta(em -> em.createQuery(
                "SELECT l FROM Livro l WHERE l.quantidadeDisponivel > 0 ORDER BY l.titulo", Livro.class).getResultList());
    }

    public Livro buscarPorId(int id) {
        return consulta(em -> em.find(Livro.class, id));
    }

    public Livro atualizar(int id, String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) {
        return transacao(em -> {
            Livro livro = em.find(Livro.class, id);
            if (livro == null) throw new IllegalArgumentException("Livro não encontrado.");
            livro.setTitulo(titulo); livro.setAutor(autor); livro.setAno(ano); livro.setIsbn(isbn);
            livro.atualizarQuantidadeTotal(quantidadeTotal);
            return livro;
        });
    }

    public void excluir(int id) {
        transacao(em -> {
            Livro livro = em.find(Livro.class, id);
            if (livro == null) return null;
            Long historico = em.createQuery("SELECT COUNT(e) FROM Emprestimo e WHERE e.livro.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (historico > 0) throw new IllegalStateException("Não é possível excluir: o livro possui histórico de empréstimos.");
            em.remove(livro);
            return null;
        });
    }

    private <T> T consulta(Function<EntityManager, T> operacao) {
        EntityManager em = JpaUtil.novoEntityManager();
        try { return operacao.apply(em); }
        finally { em.close(); }
    }

    private <T> T transacao(Function<EntityManager, T> operacao) {
        EntityManager em = JpaUtil.novoEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultado = operacao.apply(em);
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) tx.rollback();
            throw ex;
        } finally { em.close(); }
    }
}
