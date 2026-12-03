package controller;

import dao.UsuarioDAO;
import model.Usuario;
import view.LoginView;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.SwingUtilities;

/** Coordena a autenticacao entre LoginView e UsuarioDAO. */
public class LoginController {
    private final LoginView view;
    private final UsuarioDAO usuarioDAO;

    public LoginController() {
        this(new LoginView(), new UsuarioDAO());
    }

    public LoginController(LoginView view, UsuarioDAO usuarioDAO) {
        this.view = view;
        this.usuarioDAO = usuarioDAO;
    }

    public void iniciar() {
        view.setLoginHandler(this::autenticar);
        view.setVisible(true);
    }

    private void autenticar(String email, char[] senha) {
        try {
            if (email == null || email.isBlank() || senha == null || senha.length == 0) {
                view.mostrarErro("Informe o e-mail e a senha.");
                return;
            }
            Optional<Usuario> autenticado = usuarioDAO.autenticar(email, senha);
            if (autenticado.isPresent()) {
                view.dispose();
                new MenuPrincipalController(autenticado.get()).iniciar();
            } else {
                view.mostrarErro("E-mail ou senha invalidos.");
            }
        } catch (SQLException ex) {
            view.mostrarErro("Nao foi possivel acessar o banco de dados. Verifique o MySQL, o Connector/J e as configuracoes.\nDetalhe: " + ex.getMessage());
        } finally {
            if (senha != null) Arrays.fill(senha, '\0');
        }
    }

    public static void abrir() {
        SwingUtilities.invokeLater(() -> new LoginController().iniciar());
    }
}
