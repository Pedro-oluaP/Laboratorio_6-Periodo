package dao;

import database.DatabaseConnection;
import model.Usuario;
import util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Acesso a dados e autenticacao de usuarios. */
public class UsuarioDAO {
    public Optional<Usuario> autenticar(String email, char[] senha) throws SQLException {
        String sql = "SELECT id, nome, email, senha FROM usuario WHERE email = ?";
        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(senha, rs.getString("senha"))) {
                    return Optional.of(new Usuario(
                            rs.getInt("id"), rs.getString("nome"), rs.getString("email")));
                }
            }
        }
        return Optional.empty();
    }
}
