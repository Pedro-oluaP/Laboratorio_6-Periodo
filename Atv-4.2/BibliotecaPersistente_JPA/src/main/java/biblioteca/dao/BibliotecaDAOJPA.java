package biblioteca.dao;

import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import biblioteca.model.Usuario;
import biblioteca.persistence.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/** Implementação principal da persistência usando JPA/Hibernate e JPQL. */
public class BibliotecaDAOJPA implements BibliotecaRepository {
    private final LivroDAOJPA livroDAO = new LivroDAOJPA();

    @Override public boolean isDemo() { return false; }
    @Override public String getTecnologia() { return "Persistência ativa: JPA / Hibernate + MySQL"; }

    @Override public List<Livro> listarLivros() { return livroDAO.listarTodos(); }
    @Override public List<Livro> listarLivrosDisponiveis() { return livroDAO.listarDisponiveis(); }

    @Override public void inserirLivro(String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) {
        livroDAO.salvar(new Livro(titulo, vazioNull(autor), ano, vazioNull(isbn), quantidadeTotal));
    }

    @Override public void atualizarLivro(int id, String titulo, String autor, Integer ano, String isbn, int quantidadeTotal) {
        livroDAO.atualizar(id, titulo, vazioNull(autor), ano, vazioNull(isbn), quantidadeTotal);
    }

    @Override public void excluirLivro(int id) { livroDAO.excluir(id); }

    @Override public List<Membro> listarMembros() {
        return consulta(em -> em.createQuery("SELECT u FROM Usuario u ORDER BY u.id", Usuario.class)
                .getResultList().stream().map(Usuario::toMembro).toList());
    }

    @Override public void inserirMembro(String nome, String matricula, String contato) {
        transacao(em -> {
            Long duplicados = em.createQuery("SELECT COUNT(u) FROM Usuario u WHERE u.matricula = :matricula", Long.class)
                    .setParameter("matricula", matricula).getSingleResult();
            if (duplicados > 0) throw new IllegalArgumentException("Já existe membro com esta matrícula.");
            em.persist(new Usuario(nome, matricula, vazioNull(contato)));
            return null;
        });
    }

    @Override public void atualizarMembro(int id, String nome, String matricula, String contato) {
        transacao(em -> {
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) throw new IllegalArgumentException("Membro não encontrado.");
            Long duplicados = em.createQuery("SELECT COUNT(u) FROM Usuario u WHERE u.matricula = :matricula AND u.id <> :id", Long.class)
                    .setParameter("matricula", matricula).setParameter("id", id).getSingleResult();
            if (duplicados > 0) throw new IllegalArgumentException("Já existe outro membro com esta matrícula.");
            usuario.setNome(nome); usuario.setMatricula(matricula); usuario.setContato(vazioNull(contato));
            return null;
        });
    }

    @Override public void excluirMembro(int id) {
        transacao(em -> {
            Usuario usuario = em.find(Usuario.class, id);
            if (usuario == null) return null;
            Long historico = em.createQuery("SELECT COUNT(e) FROM Emprestimo e WHERE e.usuario.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (historico > 0) throw new IllegalStateException("Não é possível excluir: o membro possui histórico de empréstimos.");
            em.remove(usuario);
            return null;
        });
    }

    /** JOIN FETCH evita LazyInitializationException ao montar a JTable fora do EntityManager. */
    @Override public List<Emprestimo> listarEmprestimos(String filtro) {
        return consulta(em -> {
            String jpql = "SELECT e FROM Emprestimo e JOIN FETCH e.livro JOIN FETCH e.usuario";
            if ("Ativos".equals(filtro)) jpql += " WHERE e.situacao = :situacao";
            else if ("Finalizados".equals(filtro)) jpql += " WHERE e.situacao = :situacao";
            jpql += " ORDER BY e.id DESC";
            var query = em.createQuery(jpql, Emprestimo.class);
            if ("Ativos".equals(filtro)) query.setParameter("situacao", Emprestimo.Situacao.ATIVO);
            if ("Finalizados".equals(filtro)) query.setParameter("situacao", Emprestimo.Situacao.FINALIZADO);
            return query.getResultList();
        });
    }

    @Override public void realizarEmprestimo(int livroId, int membroId, LocalDate dataInicio, LocalDate dataPrevista) {
        transacao(em -> {
            if (dataInicio == null || dataPrevista == null || dataPrevista.isBefore(dataInicio))
                throw new IllegalArgumentException("A previsão de devolução deve ser igual ou posterior à data do empréstimo.");
            Livro livro = em.find(Livro.class, livroId, LockModeType.PESSIMISTIC_WRITE);
            if (livro == null) throw new IllegalArgumentException("Livro não encontrado.");
            Usuario usuario = em.find(Usuario.class, membroId);
            if (usuario == null) throw new IllegalArgumentException("Membro/usuário não encontrado.");
            livro.registrarRetirada();
            em.persist(new Emprestimo(livro, usuario, dataInicio, dataPrevista));
            return null;
        });
    }

    @Override public void encerrarEmprestimo(int emprestimoId, LocalDate dataFim) {
        transacao(em -> {
            Emprestimo emprestimo = em.find(Emprestimo.class, emprestimoId, LockModeType.PESSIMISTIC_WRITE);
            if (emprestimo == null) throw new IllegalArgumentException("Empréstimo não encontrado.");
            emprestimo.finalizar(dataFim);
            Livro livro = em.find(Livro.class, emprestimo.getLivro().getId(), LockModeType.PESSIMISTIC_WRITE);
            if (livro == null) throw new IllegalStateException("O livro associado ao empréstimo não foi encontrado.");
            livro.registrarDevolucao();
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

    private static String vazioNull(String texto) { return texto == null || texto.isBlank() ? null : texto.trim(); }
}
