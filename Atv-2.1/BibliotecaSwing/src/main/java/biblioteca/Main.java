package biblioteca;

import biblioteca.visao.TelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do programa (execute esta classe no NetBeans: F6).
 */
public class Main {

    public static void main(String[] args) {
        // Usa a aparência nativa do sistema operacional (visual mais agradável)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // se falhar, o Swing usa o visual padrão
        }

        // Toda interface Swing deve ser criada na thread de eventos (EDT)
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
