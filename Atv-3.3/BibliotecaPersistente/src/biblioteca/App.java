package biblioteca;

import biblioteca.dao.BibliotecaDAO;
import biblioteca.ui.TelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada do projeto Java Application (Ant, sem Maven). */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            BibliotecaDAO dao = new BibliotecaDAO();
            TelaPrincipal tela = new TelaPrincipal(dao);
            tela.setVisible(true);
        });
    }
}
