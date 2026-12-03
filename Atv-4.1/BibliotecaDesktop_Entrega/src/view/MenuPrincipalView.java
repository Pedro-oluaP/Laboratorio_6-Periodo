package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Janela principal apos autenticacao. */
public class MenuPrincipalView extends JFrame {
    private static final Color NAVY = new Color(21, 42, 68);
    private final JPanel content = new JPanel(new BorderLayout());
    private Runnable abrirLivrosHandler;
    private Runnable logoutHandler;

    public MenuPrincipalView(String nomeUsuario) {
        setTitle("Biblioteca - Painel administrativo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 780);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 251));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        JLabel brand = new JLabel("  Conhecimento para Todos   /   Biblioteca");
        brand.setForeground(NAVY); brand.setFont(new Font("SansSerif", Font.BOLD, 16));
        brand.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 8));
        JLabel user = new JLabel("Conectado: " + nomeUsuario + "   ");
        user.setForeground(new Color(71, 85, 105)); user.setFont(new Font("SansSerif", Font.PLAIN, 12));
        header.add(brand, BorderLayout.WEST); header.add(user, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(210, 600));
        sidebar.setLayout(new javax.swing.BoxLayout(sidebar, javax.swing.BoxLayout.Y_AXIS));
        JLabel section = new JLabel("  MENU PRINCIPAL");
        section.setForeground(new Color(148, 163, 184));
        section.setFont(new Font("SansSerif", Font.BOLD, 11));
        section.setBorder(BorderFactory.createEmptyBorder(24, 8, 14, 8));
        sidebar.add(section);
        JButton books = navButton("  Acervo de livros");
        books.addActionListener(e -> { if (abrirLivrosHandler != null) abrirLivrosHandler.run(); });
        sidebar.add(books);
        JButton logout = navButton("  Sair do sistema");
        logout.setForeground(new Color(254, 202, 202));
        logout.addActionListener(e -> { if (logoutHandler != null) logoutHandler.run(); });
        sidebar.add(javax.swing.Box.createVerticalGlue());
        sidebar.add(logout);
        sidebar.add(javax.swing.Box.createVerticalStrut(24));
        add(sidebar, BorderLayout.WEST);

        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        add(content, BorderLayout.CENTER);
        mostrarBoasVindas();
    }

    private JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(210, 46));
        button.setPreferredSize(new Dimension(210, 46));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(35, 61, 91));
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return button;
    }

    public void setAbrirLivrosHandler(Runnable handler) { abrirLivrosHandler = handler; }
    public void setLogoutHandler(Runnable handler) { logoutHandler = handler; }

    public void setConteudo(Component component) {
        content.removeAll();
        content.add(component, BorderLayout.CENTER);
        content.revalidate(); content.repaint();
    }

    private void mostrarBoasVindas() {
        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setOpaque(false);
        JLabel text = new JLabel("<html><div style='text-align:center'><h1>Bem-vindo(a) ao acervo</h1>Selecione <b>Acervo de livros</b> no menu para gerenciar os registros.</div></html>");
        text.setForeground(NAVY);
        welcome.add(text);
        setConteudo(welcome);
    }
}
