package biblioteca.dao;

import biblioteca.db.ConnectionFactory;
import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Implementação JDBC preservada para comparação didática com BibliotecaDAOJPA. */
public class BibliotecaDAOJDBC implements BibliotecaRepository {
    @Override public boolean isDemo() { return false; }
    @Override public String getTecnologia() { return "Persistência ativa: JDBC / PreparedStatement + MySQL"; }

    @Override public List<Livro> listarLivros() throws SQLException {
        String sql = "SELECT id,titulo,autor,ano,isbn,quantidade_total,quantidade_disponivel FROM livro ORDER BY id";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Livro> lista = new ArrayList<>();
            while (rs.next()) lista.add(mapLivro(rs));
            return lista;
        }
    }

    @Override public List<Livro> listarLivrosDisponiveis() throws SQLException {
        String sql = "SELECT id,titulo,autor,ano,isbn,quantidade_total,quantidade_disponivel FROM livro WHERE quantidade_disponivel > 0 ORDER BY titulo";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Livro> lista = new ArrayList<>(); while (rs.next()) lista.add(mapLivro(rs)); return lista;
        }
    }

    @Override public void inserirLivro(String titulo, String autor, Integer ano, String isbn, int total) throws SQLException {
        if (total < 1) throw new IllegalArgumentException("A quantidade total deve ser pelo menos 1.");
        String sql = "INSERT INTO livro(titulo,autor,ano,isbn,quantidade_total,quantidade_disponivel) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,titulo); ps.setString(2,nullSeVazio(autor)); if (ano == null) ps.setNull(3,Types.INTEGER); else ps.setInt(3,ano);
            ps.setString(4,nullSeVazio(isbn)); ps.setInt(5,total); ps.setInt(6,total); ps.executeUpdate();
        }
    }

    @Override public void atualizarLivro(int id, String titulo, String autor, Integer ano, String isbn, int novoTotal) throws SQLException {
        if (novoTotal < 1) throw new IllegalArgumentException("A quantidade total deve ser pelo menos 1.");
        String sql = "UPDATE livro SET titulo=?,autor=?,ano=?,isbn=?,quantidade_disponivel=quantidade_disponivel+(?-quantidade_total),quantidade_total=? WHERE id=? AND quantidade_disponivel+(?-quantidade_total)>=0";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1,titulo); ps.setString(2,nullSeVazio(autor)); if (ano == null) ps.setNull(3,Types.INTEGER); else ps.setInt(3,ano);
            ps.setString(4,nullSeVazio(isbn)); ps.setInt(5,novoTotal); ps.setInt(6,novoTotal); ps.setInt(7,id); ps.setInt(8,novoTotal);
            if (ps.executeUpdate() == 0) throw new SQLException("Livro não encontrado ou o total informado é menor que os exemplares emprestados.");
        }
    }

    @Override public void excluirLivro(int id) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM livro WHERE id=?")) {
            ps.setInt(1,id); ps.executeUpdate();
        } catch (SQLException ex) { if ("23000".equals(ex.getSQLState())) throw new SQLException("Não é possível excluir livro com histórico de empréstimos.", ex); throw ex; }
    }

    @Override public List<Membro> listarMembros() throws SQLException {
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,nome,matricula,contato FROM membro ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            List<Membro> lista = new ArrayList<>(); while (rs.next()) lista.add(new Membro(rs.getInt("id"),rs.getString("nome"),rs.getString("matricula"),rs.getString("contato"))); return lista;
        }
    }

    @Override public void inserirMembro(String nome, String matricula, String contato) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO membro(nome,matricula,contato) VALUES(?,?,?)")) {
            ps.setString(1,nome); ps.setString(2,matricula); ps.setString(3,nullSeVazio(contato)); ps.executeUpdate();
        } catch (SQLException ex) { if ("23000".equals(ex.getSQLState())) throw new SQLException("Matrícula já cadastrada.", ex); throw ex; }
    }

    @Override public void atualizarMembro(int id, String nome, String matricula, String contato) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE membro SET nome=?,matricula=?,contato=? WHERE id=?")) {
            ps.setString(1,nome); ps.setString(2,matricula); ps.setString(3,nullSeVazio(contato)); ps.setInt(4,id);
            if (ps.executeUpdate() == 0) throw new SQLException("Membro não encontrado.");
        } catch (SQLException ex) { if ("23000".equals(ex.getSQLState())) throw new SQLException("Matrícula já cadastrada.", ex); throw ex; }
    }

    @Override public void excluirMembro(int id) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM membro WHERE id=?")) {
            ps.setInt(1,id); ps.executeUpdate();
        } catch (SQLException ex) { if ("23000".equals(ex.getSQLState())) throw new SQLException("Não é possível excluir membro com histórico de empréstimos.", ex); throw ex; }
    }

    @Override public List<Emprestimo> listarEmprestimos(String filtro) throws SQLException {
        String sql = "SELECT e.id,e.livro_id,e.membro_id,l.titulo AS titulo_livro,m.nome AS nome_membro,e.data_inicio,e.data_prevista,e.data_fim,e.situacao " +
                "FROM emprestimo e JOIN livro l ON l.id=e.livro_id JOIN membro m ON m.id=e.membro_id";
        if ("Ativos".equals(filtro)) sql += " WHERE e.situacao='ATIVO'";
        else if ("Finalizados".equals(filtro)) sql += " WHERE e.situacao='FINALIZADO'";
        sql += " ORDER BY e.id DESC";
        try (Connection c = ConnectionFactory.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<Emprestimo> lista = new ArrayList<>();
            while (rs.next()) lista.add(new Emprestimo(rs.getInt("id"),rs.getInt("livro_id"),rs.getInt("membro_id"),rs.getString("titulo_livro"),rs.getString("nome_membro"),
                    textoData(rs.getDate("data_inicio")),textoData(rs.getDate("data_prevista")),textoData(rs.getDate("data_fim")),rs.getString("situacao")));
            return lista;
        }
    }

    @Override public void realizarEmprestimo(int livroId, int membroId, LocalDate inicio, LocalDate prevista) throws SQLException {
        if (inicio == null || prevista == null || prevista.isBefore(inicio)) throw new IllegalArgumentException("A previsão deve ser igual ou posterior à data do empréstimo.");
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                int disponivel;
                try (PreparedStatement lock = c.prepareStatement("SELECT quantidade_disponivel FROM livro WHERE id=? FOR UPDATE")) {
                    lock.setInt(1,livroId); try (ResultSet rs = lock.executeQuery()) { if (!rs.next()) throw new SQLException("Livro não encontrado."); disponivel = rs.getInt(1); }
                }
                try (PreparedStatement check = c.prepareStatement("SELECT id FROM membro WHERE id=?")) {
                    check.setInt(1,membroId); try (ResultSet rs=check.executeQuery()) { if (!rs.next()) throw new SQLException("Usuário/membro não encontrado."); }
                }
                if (disponivel < 1) throw new SQLException("Não há exemplares disponíveis deste livro.");
                try (PreparedStatement upd = c.prepareStatement("UPDATE livro SET quantidade_disponivel=quantidade_disponivel-1 WHERE id=? AND quantidade_disponivel>0")) {
                    upd.setInt(1,livroId); if (upd.executeUpdate() != 1) throw new SQLException("O exemplar deixou de estar disponível.");
                }
                try (PreparedStatement ins = c.prepareStatement("INSERT INTO emprestimo(livro_id,membro_id,data_inicio,data_prevista,situacao) VALUES(?,?,?,?, 'ATIVO')")) {
                    ins.setInt(1,livroId); ins.setInt(2,membroId); ins.setDate(3,Date.valueOf(inicio)); ins.setDate(4,Date.valueOf(prevista)); ins.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    @Override public void encerrarEmprestimo(int emprestimoId, LocalDate dataFim) throws SQLException {
        try (Connection c = ConnectionFactory.getConnection()) {
            c.setAutoCommit(false);
            try {
                int livroId;
                try (PreparedStatement ps = c.prepareStatement("SELECT livro_id,data_inicio FROM emprestimo WHERE id=? AND situacao='ATIVO' FOR UPDATE")) {
                    ps.setInt(1,emprestimoId); try (ResultSet rs=ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Empréstimo não encontrado ou já finalizado.");
                        livroId=rs.getInt("livro_id");
                        if (dataFim.isBefore(rs.getDate("data_inicio").toLocalDate())) throw new SQLException("A data da devolução não pode ser anterior ao empréstimo.");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE emprestimo SET data_fim=?,situacao='FINALIZADO' WHERE id=?")) {
                    ps.setDate(1,Date.valueOf(dataFim)); ps.setInt(2,emprestimoId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE livro SET quantidade_disponivel=quantidade_disponivel+1 WHERE id=? AND quantidade_disponivel<quantidade_total")) {
                    ps.setInt(1,livroId); if (ps.executeUpdate() != 1) throw new SQLException("Não foi possível atualizar a quantidade disponível.");
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    private static Livro mapLivro(ResultSet rs) throws SQLException {
        int ano = rs.getInt("ano"); Integer anoVal = rs.wasNull() ? null : ano;
        return new Livro(rs.getInt("id"),rs.getString("titulo"),rs.getString("autor"),anoVal,rs.getString("isbn"),rs.getInt("quantidade_total"),rs.getInt("quantidade_disponivel"));
    }
    private static String textoData(Date data) { return data == null ? null : data.toLocalDate().toString(); }
    private static String nullSeVazio(String valor) { return valor == null || valor.isBlank() ? null : valor.trim(); }
}
