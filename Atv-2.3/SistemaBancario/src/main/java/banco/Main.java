package banco;

import banco.visao.TelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada do programa (no NetBeans: botão Executar / F6).
 *
 * Aluno: NOME DO ALUNO
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // se falhar, o Swing usa o visual padrão
        }
        // Interface Swing deve ser criada na thread de eventos
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
