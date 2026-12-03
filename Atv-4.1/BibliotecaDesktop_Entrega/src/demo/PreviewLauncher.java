package demo;

import controller.LivroController;
import view.LoginView;
import view.LivroView;
import view.MenuPrincipalView;
import javax.swing.SwingUtilities;

/** Abre previews visuais com dados ficticios; nao substitui a aplicacao JDBC. */
public class PreviewLauncher {
    public static void main(String[] args) {
        String mode = args.length == 0 ? "acervo" : args[0];
        SwingUtilities.invokeLater(() -> {
            if ("login".equalsIgnoreCase(mode)) {
                new LoginView().setVisible(true);
                return;
            }
            LivroView livroView = new LivroView();
            LivroController controller = new LivroController(livroView, new MemoryLivroDAO());
            MenuPrincipalView frame = new MenuPrincipalView("Ambiente demonstrativo");
            frame.setAbrirLivrosHandler(() -> { frame.setConteudo(livroView); controller.carregarLivros(); });
            frame.setLogoutHandler(frame::dispose);
            frame.setConteudo(livroView);
            frame.setVisible(true);
            controller.carregarLivros();
            if ("formulario".equalsIgnoreCase(mode)) {
                livroView.preencherFormulario(new model.Livro(1, "O Pequeno Principe", "Antoine de Saint-Exupery", "Agir", 1943, "9788522005230", 7));
            }
        });
    }
}
