package controller;

import dao.LivroDAO;
import model.Usuario;
import view.LivroView;
import view.MenuPrincipalView;
import javax.swing.SwingUtilities;

/** Coordena navegacao da janela principal e o ciclo de vida da sessao. */
public class MenuPrincipalController {
    private final Usuario usuario;
    private final MenuPrincipalView view;

    public MenuPrincipalController(Usuario usuario) {
        this.usuario = usuario;
        this.view = new MenuPrincipalView(usuario.getNome());
    }

    public void iniciar() {
        LivroView livroView = new LivroView();
        LivroController livroController = new LivroController(livroView, new LivroDAO());
        view.setAbrirLivrosHandler(() -> {
            view.setConteudo(livroView);
            livroController.carregarLivros();
        });
        view.setLogoutHandler(() -> {
            view.dispose();
            LoginController.abrir();
        });
        view.setVisible(true);
        view.setConteudo(livroView);
        livroController.carregarLivros();
    }
}
