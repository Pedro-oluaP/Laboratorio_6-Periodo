package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Tela de autenticacao Swing. Nao executa SQL nem conhece os DAOs. */
public class LoginView extends JFrame {
    private static final Color NAVY = new Color(21, 42, 68);
    private static final Color BLUE = new Color(37, 99, 160);
    private static final Color MUTED = new Color(100, 116, 139);
    private final JTextField txtEmail = new JTextField(24);
    private final JPasswordField txtSenha = new JPasswordField(24);
    private BiConsumer<String, char[]> loginHandler;

    public LoginView() {
        setTitle("Biblioteca - Conhecimento para Todos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 570);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(244, 247, 251));

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(NAVY);
        brand.setPreferredSize(new Dimension(350, 570));
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridx = 0; bg.gridy = 0; bg.insets = new Insets(8, 30, 8, 30);
        JLabel icon = new JLabel("BIBLIOTECA", SwingConstants.CENTER);
        icon.setForeground(new Color(147, 197, 253));
        icon.setFont(new Font("SansSerif", Font.BOLD, 13));
        brand.add(icon, bg);
        bg.gridy++;
        JLabel title = new JLabel("Conhecimento\npara Todos", SwingConstants.CENTER);
        title.setText("<html><div style='text-align:center'>Conhecimento<br>para Todos</div></html>");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        brand.add(title, bg);
        bg.gridy++;
        JLabel subtitle = new JLabel("Gestao simples e organizada do acervo", SwingConstants.CENTER);
        subtitle.setForeground(new Color(203, 213, 225));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        brand.add(subtitle, bg);
        add(brand, BorderLayout.WEST);

        JPanel area = new JPanel(new GridBagLayout());
        area.setOpaque(false);
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(34, 38, 34, 38)));
        card.setPreferredSize(new Dimension(390, 390));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 0);
        JLabel heading = new JLabel("Acesse sua conta");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(NAVY);
        card.add(heading, c);
        c.gridy++;
        JLabel explain = new JLabel("Entre com seu e-mail e senha cadastrados.");
        explain.setForeground(MUTED);
        explain.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.insets = new Insets(0, 0, 24, 0);
        card.add(explain, c);
        c.gridy++;
        c.insets = new Insets(0, 0, 7, 0);
        card.add(label("E-mail"), c);
        c.gridy++; c.insets = new Insets(0, 0, 17, 0);
        styleInput(txtEmail);
        card.add(txtEmail, c);
        c.gridy++; c.insets = new Insets(0, 0, 7, 0);
        card.add(label("Senha"), c);
        c.gridy++; c.insets = new Insets(0, 0, 22, 0);
        styleInput(txtSenha);
        card.add(txtSenha, c);
        c.gridy++; c.insets = new Insets(0, 0, 12, 0);
        JButton entrar = new JButton("Entrar no sistema");
        entrar.setBackground(BLUE); entrar.setForeground(Color.WHITE);
        entrar.setFocusPainted(false); entrar.setFont(new Font("SansSerif", Font.BOLD, 14));
        entrar.setPreferredSize(new Dimension(300, 43));
        entrar.addActionListener(e -> enviarLogin());
        card.add(entrar, c);
        c.gridy++; c.insets = new Insets(12, 0, 0, 0);
        JLabel footer = new JLabel("Acesso restrito a funcionarios e voluntarios", SwingConstants.CENTER);
        footer.setForeground(MUTED); footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        card.add(footer, c);
        area.add(card);
        add(area, BorderLayout.CENTER);
        getRootPane().setDefaultButton(entrar);
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(51, 65, 85));
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 11, 10, 11)));
        field.setPreferredSize(new Dimension(300, 43));
    }

    private void enviarLogin() {
        if (loginHandler == null) return;
        char[] senha = txtSenha.getPassword();
        loginHandler.accept(txtEmail.getText().trim(), senha);
        txtSenha.setText("");
    }

    public void setLoginHandler(BiConsumer<String, char[]> handler) { this.loginHandler = handler; }
    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Falha na autenticacao", JOptionPane.ERROR_MESSAGE);
    }
}
