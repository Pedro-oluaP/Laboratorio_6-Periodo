package br.com.cadastroalunos;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Classe de inicializacao da aplicacao. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantem o visual padrao do Swing caso o tema do sistema falhe.
            }

            TelaPrincipal tela = new TelaPrincipal();
            tela.setVisible(true);
        });
    }
}
