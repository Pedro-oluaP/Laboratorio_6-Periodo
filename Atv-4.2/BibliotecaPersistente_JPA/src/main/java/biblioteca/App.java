package biblioteca;

import biblioteca.dao.BibliotecaRepository;
import biblioteca.dao.BibliotecaRepositoryFactory;
import biblioteca.persistence.JpaUtil;
import biblioteca.ui.TelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Inicializa a aplicação. JPA/Hibernate é o provedor padrão; JDBC pode ser selecionado por propriedade. */
public class App {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(JpaUtil::fechar));
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            try {
                BibliotecaRepository repository = BibliotecaRepositoryFactory.criar();
                new TelaPrincipal(repository).setVisible(true);
            } catch (RuntimeException ex) {
                UIManager.put("OptionPane.messageFont", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Não foi possível iniciar a persistência. Confira MySQL, persistence.xml e dependências.\n\n" + ex.getMessage(),
                        "Falha ao iniciar", javax.swing.JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }
}
