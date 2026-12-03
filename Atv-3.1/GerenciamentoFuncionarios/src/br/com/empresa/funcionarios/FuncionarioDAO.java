package br.com.empresa.funcionarios;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Acesso a dados dos funcionários. As consultas usam PreparedStatement. */
public class FuncionarioDAO {
    private static final boolean MODO_DEMO = Boolean.parseBoolean(System.getProperty("cadastro.demo", "false"));
    private static final List<Funcionario> DADOS_DEMO = new ArrayList<>();
    private static int proximoIdDemo = 1;

    public void inserir(Funcionario funcionario) throws SQLException {
        if (MODO_DEMO) {
            funcionario.setId(proximoIdDemo++);
            synchronized (DADOS_DEMO) { DADOS_DEMO.add(copiar(funcionario)); }
            return;
        }
        String sql = "INSERT INTO funcionarios (nome, cargo, data_contratacao, salario) VALUES (?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getCargo());
            stmt.setDate(3, Date.valueOf(funcionario.getDataContratacao()));
            stmt.setBigDecimal(4, funcionario.getSalario());
            stmt.executeUpdate();
        }
    }

    public List<Funcionario> listar() throws SQLException {
        if (MODO_DEMO) {
            synchronized (DADOS_DEMO) {
                List<Funcionario> copia = new ArrayList<>();
                for (Funcionario f : DADOS_DEMO) copia.add(copiar(f));
                copia.sort(Comparator.comparingInt(Funcionario::getId));
                return copia;
            }
        }
        String sql = "SELECT id, nome, cargo, data_contratacao, salario FROM funcionarios ORDER BY id";
        List<Funcionario> funcionarios = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                funcionarios.add(new Funcionario(
                        rs.getInt("id"), rs.getString("nome"), rs.getString("cargo"),
                        rs.getDate("data_contratacao").toLocalDate(), rs.getBigDecimal("salario")));
            }
        }
        return funcionarios;
    }

    public void atualizar(Funcionario funcionario) throws SQLException {
        if (MODO_DEMO) {
            synchronized (DADOS_DEMO) {
                for (int i = 0; i < DADOS_DEMO.size(); i++) {
                    if (DADOS_DEMO.get(i).getId() == funcionario.getId()) {
                        DADOS_DEMO.set(i, copiar(funcionario));
                        return;
                    }
                }
            }
            throw new SQLException("Funcionário não encontrado para atualização.");
        }
        String sql = "UPDATE funcionarios SET nome = ?, cargo = ?, data_contratacao = ?, salario = ? WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, funcionario.getNome());
            stmt.setString(2, funcionario.getCargo());
            stmt.setDate(3, Date.valueOf(funcionario.getDataContratacao()));
            stmt.setBigDecimal(4, funcionario.getSalario());
            stmt.setInt(5, funcionario.getId());
            if (stmt.executeUpdate() == 0) throw new SQLException("Funcionário não encontrado.");
        }
    }

    public void excluir(int id) throws SQLException {
        if (MODO_DEMO) {
            synchronized (DADOS_DEMO) {
                boolean removido = DADOS_DEMO.removeIf(f -> f.getId() == id);
                if (!removido) throw new SQLException("Funcionário não encontrado para exclusão.");
            }
            return;
        }
        String sql = "DELETE FROM funcionarios WHERE id = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            if (stmt.executeUpdate() == 0) throw new SQLException("Funcionário não encontrado.");
        }
    }

    public static boolean isModoDemo() { return MODO_DEMO; }

    private static Funcionario copiar(Funcionario f) {
        return new Funcionario(f.getId(), f.getNome(), f.getCargo(), f.getDataContratacao(), f.getSalario());
    }
}
