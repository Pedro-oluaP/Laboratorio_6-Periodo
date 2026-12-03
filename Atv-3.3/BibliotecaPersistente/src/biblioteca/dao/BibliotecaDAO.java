package biblioteca.dao;

import biblioteca.db.ConnectionFactory;
import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Camada de acesso a dados. No uso normal, todas as operações são executadas
 * no MySQL por JDBC/PreparedStatement. O modo demo usa coleções em memória
 * exclusivamente para apresentação/teste sem servidor; não persiste dados.
 */
public class BibliotecaDAO {
    private final boolean demo;
    private final List<Livro> livrosDemo = new ArrayList<>();
    private final List<Membro> membrosDemo = new ArrayList<>();
    private final List<Emprestimo> emprestimosDemo = new ArrayList<>();
    private int proximoLivro = 1, proximoMembro = 1, proximoEmprestimo = 1;

    public BibliotecaDAO() { this.demo = Boolean.getBoolean("biblioteca.demo"); }
    public boolean isDemo() { return demo; }

    // ------------------------------- LIVROS -------------------------------
    public List<Livro> listarLivros() throws SQLException {
        if (demo) return new ArrayList<>(livrosDemo);
        String sql = "SELECT id, titulo, autor, ano, isbn FROM livro ORDER BY id";
        List<Livro> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int ano = rs.getInt("ano"); Integer anoObj = rs.wasNull() ? null : ano;
                lista.add(new Livro(rs.getInt("id"), rs.getString("titulo"),
                        rs.getString("autor"), anoObj, rs.getString("isbn")));
            }
        }
        return lista;
    }

    public void inserirLivro(String titulo, String autor, Integer ano, String isbn) throws SQLException {
        if (demo) { livrosDemo.add(new Livro(proximoLivro++, titulo, autor, ano, isbn)); return; }
        String sql = "INSERT INTO livro (titulo, autor, ano, isbn) VALUES (?, ?, ?, ?)";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, titulo); ps.setString(2, vazioParaNull(autor));
            if (ano == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, ano);
            ps.setString(4, vazioParaNull(isbn)); ps.executeUpdate();
        }
    }

    public void atualizarLivro(int id, String titulo, String autor, Integer ano, String isbn) throws SQLException {
        if (demo) {
            for (Livro l : livrosDemo) if (l.getId() == id) {
                l.setTitulo(titulo); l.setAutor(autor); l.setAno(ano); l.setIsbn(isbn); return;
            }
            throw new SQLException("Livro não encontrado.");
        }
        String sql = "UPDATE livro SET titulo=?, autor=?, ano=?, isbn=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, titulo); ps.setString(2, vazioParaNull(autor));
            if (ano == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, ano);
            ps.setString(4, vazioParaNull(isbn)); ps.setInt(5, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Livro não encontrado.");
        }
    }

    public void excluirLivro(int id) throws SQLException {
        if (demo) {
            for (Emprestimo e : emprestimosDemo) if (e.getLivroId() == id)
                throw new SQLException("Não é possível excluir: o livro possui histórico de empréstimo.");
            livrosDemo.removeIf(l -> l.getId() == id); return;
        }
        String sql = "DELETE FROM livro WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException ex) {
            if ("23000".equals(ex.getSQLState()))
                throw new SQLException("Não é possível excluir este livro porque há empréstimos vinculados a ele.", ex);
            throw ex;
        }
    }

    public List<Livro> listarLivrosDisponiveis() throws SQLException {
        if (demo) {
            List<Livro> result = new ArrayList<>();
            for (Livro l : livrosDemo) {
                boolean ocupado = false;
                for (Emprestimo e : emprestimosDemo) if (e.getLivroId() == l.getId() && e.isAtivo()) ocupado = true;
                if (!ocupado) result.add(l);
            }
            return result;
        }
        String sql = "SELECT l.id, l.titulo, l.autor, l.ano, l.isbn FROM livro l " +
                "WHERE NOT EXISTS (SELECT 1 FROM emprestimo e WHERE e.livro_id=l.id AND e.data_fim IS NULL) ORDER BY l.titulo";
        List<Livro> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int ano = rs.getInt("ano"); Integer anoObj = rs.wasNull() ? null : ano;
                lista.add(new Livro(rs.getInt("id"), rs.getString("titulo"), rs.getString("autor"), anoObj, rs.getString("isbn")));
            }
        }
        return lista;
    }

    // ------------------------------- MEMBROS ------------------------------
    public List<Membro> listarMembros() throws SQLException {
        if (demo) return new ArrayList<>(membrosDemo);
        String sql = "SELECT id, nome, matricula, contato FROM membro ORDER BY id";
        List<Membro> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Membro(rs.getInt("id"), rs.getString("nome"),
                    rs.getString("matricula"), rs.getString("contato")));
        }
        return lista;
    }

    public void inserirMembro(String nome, String matricula, String contato) throws SQLException {
        if (demo) {
            for (Membro m : membrosDemo) if (m.getMatricula().equalsIgnoreCase(matricula))
                throw new SQLException("Já existe membro com esta matrícula.");
            membrosDemo.add(new Membro(proximoMembro++, nome, matricula, contato)); return;
        }
        String sql = "INSERT INTO membro (nome, matricula, contato) VALUES (?, ?, ?)";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome); ps.setString(2, matricula); ps.setString(3, vazioParaNull(contato)); ps.executeUpdate();
        } catch (SQLException ex) { throw traduzDuplicidade(ex, "Matrícula já cadastrada."); }
    }

    public void atualizarMembro(int id, String nome, String matricula, String contato) throws SQLException {
        if (demo) {
            for (Membro m : membrosDemo) if (m.getId() == id) {
                for (Membro outro : membrosDemo) if (outro.getId() != id && outro.getMatricula().equalsIgnoreCase(matricula))
                    throw new SQLException("Já existe membro com esta matrícula.");
                m.setNome(nome); m.setMatricula(matricula); m.setContato(contato); return;
            }
            throw new SQLException("Membro não encontrado.");
        }
        String sql = "UPDATE membro SET nome=?, matricula=?, contato=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome); ps.setString(2, matricula); ps.setString(3, vazioParaNull(contato)); ps.setInt(4, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Membro não encontrado.");
        } catch (SQLException ex) { throw traduzDuplicidade(ex, "Matrícula já cadastrada."); }
    }

    public void excluirMembro(int id) throws SQLException {
        if (demo) {
            for (Emprestimo e : emprestimosDemo) if (e.getMembroId() == id)
                throw new SQLException("Não é possível excluir: o membro possui histórico de empréstimo.");
            membrosDemo.removeIf(m -> m.getId() == id); return;
        }
        String sql = "DELETE FROM membro WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id); ps.executeUpdate();
        } catch (SQLException ex) {
            if ("23000".equals(ex.getSQLState()))
                throw new SQLException("Não é possível excluir este membro porque há empréstimos vinculados a ele.", ex);
            throw ex;
        }
    }

    // ----------------------------- EMPRÉSTIMOS ----------------------------
    public List<Emprestimo> listarEmprestimos(String filtro) throws SQLException {
        if (demo) {
            List<Emprestimo> result = new ArrayList<>();
            for (Emprestimo e : emprestimosDemo) {
                if ("Ativos".equals(filtro) && !e.isAtivo()) continue;
                if ("Finalizados".equals(filtro) && e.isAtivo()) continue;
                result.add(e);
            }
            return result;
        }
        String where = "";
        if ("Ativos".equals(filtro)) where = " WHERE e.data_fim IS NULL";
        else if ("Finalizados".equals(filtro)) where = " WHERE e.data_fim IS NOT NULL";
        String sql = "SELECT e.id, e.livro_id, e.membro_id, l.titulo AS titulo_livro, " +
                "m.nome AS nome_membro, DATE_FORMAT(e.data_inicio,'%Y-%m-%d') AS inicio, " +
                "DATE_FORMAT(e.data_fim,'%Y-%m-%d') AS fim FROM emprestimo e " +
                "JOIN livro l ON l.id=e.livro_id JOIN membro m ON m.id=e.membro_id" + where + " ORDER BY e.id DESC";
        List<Emprestimo> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Emprestimo(rs.getInt("id"), rs.getInt("livro_id"),
                    rs.getInt("membro_id"), rs.getString("titulo_livro"), rs.getString("nome_membro"),
                    rs.getString("inicio"), rs.getString("fim")));
        }
        return lista;
    }

    public void realizarEmprestimo(int livroId, int membroId, LocalDate dataInicio) throws SQLException {
        if (demo) {
            Livro livro = livrosDemo.stream().filter(l -> l.getId() == livroId).findFirst()
                    .orElseThrow(() -> new SQLException("Selecione um livro válido."));
            Membro membro = membrosDemo.stream().filter(m -> m.getId() == membroId).findFirst()
                    .orElseThrow(() -> new SQLException("Selecione um membro válido."));
            for (Emprestimo e : emprestimosDemo) if (e.getLivroId() == livroId && e.isAtivo())
                throw new SQLException("Este livro já possui um empréstimo ativo.");
            emprestimosDemo.add(new Emprestimo(proximoEmprestimo++, livroId, membroId,
                    livro.getTitulo(), membro.getNome(), dataInicio.toString(), null)); return;
        }
        String sql = "INSERT INTO emprestimo (livro_id, membro_id, data_inicio) VALUES (?, ?, ?)";
        // A transação bloqueia a linha do livro e impede dois empréstimos ativos simultâneos.
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement lock = c.prepareStatement("SELECT id FROM livro WHERE id=? FOR UPDATE")) {
                    lock.setInt(1, livroId);
                    try (ResultSet rs = lock.executeQuery()) { if (!rs.next()) throw new SQLException("Livro não encontrado."); }
                }
                try (PreparedStatement check = c.prepareStatement("SELECT id FROM emprestimo WHERE livro_id=? AND data_fim IS NULL")) {
                    check.setInt(1, livroId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) throw new SQLException("Este livro já possui um empréstimo ativo.");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, livroId); ps.setInt(2, membroId); ps.setDate(3, Date.valueOf(dataInicio)); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    public void encerrarEmprestimo(int emprestimoId, LocalDate dataFim) throws SQLException {
        if (demo) {
            for (int i = 0; i < emprestimosDemo.size(); i++) {
                Emprestimo e = emprestimosDemo.get(i);
                if (e.getId() == emprestimoId) {
                    if (!e.isAtivo()) throw new SQLException("Este empréstimo já foi finalizado.");
                    if (dataFim.isBefore(LocalDate.parse(e.getDataInicio())))
                        throw new SQLException("A data final não pode ser anterior à data inicial.");
                    emprestimosDemo.set(i, new Emprestimo(e.getId(), e.getLivroId(), e.getMembroId(),
                            e.getTituloLivro(), e.getNomeMembro(), e.getDataInicio(), dataFim.toString())); return;
                }
            }
            throw new SQLException("Selecione um empréstimo ativo.");
        }
        String sql = "UPDATE emprestimo SET data_fim=? WHERE id=? AND data_fim IS NULL";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dataFim)); ps.setInt(2, emprestimoId);
            if (ps.executeUpdate() == 0) throw new SQLException("Empréstimo não encontrado ou já finalizado.");
        }
    }

    private static String vazioParaNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
    private static SQLException traduzDuplicidade(SQLException ex, String mensagem) {
        return "23000".equals(ex.getSQLState()) ? new SQLException(mensagem, ex) : ex;
    }
}
