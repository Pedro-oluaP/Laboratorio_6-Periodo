package biblioteca;

import biblioteca.dao.BibliotecaDAODemo;
import biblioteca.ui.TelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Inicializador separado para capturar evidências visuais sem usar o banco real. */
public class DemoApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
            new TelaPrincipal(new BibliotecaDAODemo()).setVisible(true);
        });
    }
}
