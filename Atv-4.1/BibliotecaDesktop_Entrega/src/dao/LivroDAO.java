package dao;

import database.DatabaseConnection;
import model.Livro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Todas as instrucoes SQL relacionadas a livro ficam concentradas nesta classe. */
public class LivroDAO {
    public boolean inserir(Livro livro) throws SQLException {
        String sql = "INSERT INTO livro (titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, livro);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Livro> listarTodos() throws SQLException {
        String sql = "SELECT id, titulo, autor, editora, ano_publicacao, isbn, quantidade FROM livro ORDER BY titulo";
        List<Livro> livros = new ArrayList<>();
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) livros.add(mapear(rs));
        }
        return livros;
    }

    public Optional<Livro> buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, titulo, autor, editora, ano_publicacao, isbn, quantidade FROM livro WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        }
        return Optional.empty();
    }

    public List<Livro> pesquisar(String termo) throws SQLException {
        String sql = "SELECT id, titulo, autor, editora, ano_publicacao, isbn, quantidade "
                + "FROM livro WHERE titulo LIKE ? OR autor LIKE ? ORDER BY titulo";
        List<Livro> livros = new ArrayList<>();
        String filtro = "%" + termo.trim() + "%";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) livros.add(mapear(rs));
            }
        }
        return livros;
    }

    public boolean atualizar(Livro livro) throws SQLException {
        String sql = "UPDATE livro SET titulo = ?, autor = ?, editora = ?, ano_publicacao = ?, isbn = ?, quantidade = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, livro);
            ps.setInt(7, livro.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM livro WHERE id = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private void preencherParametros(PreparedStatement ps, Livro livro) throws SQLException {
        ps.setString(1, livro.getTitulo().trim());
        ps.setString(2, livro.getAutor().trim());
        ps.setString(3, livro.getEditora().trim());
        ps.setInt(4, livro.getAnoPublicacao());
        ps.setString(5, livro.getIsbn().trim());
        ps.setInt(6, livro.getQuantidade());
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(rs.getInt("id"), rs.getString("titulo"), rs.getString("autor"),
                rs.getString("editora"), rs.getInt("ano_publicacao"),
                rs.getString("isbn"), rs.getInt("quantidade"));
    }
}
