package biblioteca.ui;

import biblioteca.dao.BibliotecaDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Tela de entrada: cada botão abre o módulo Swing correspondente. */
public class TelaPrincipal extends JFrame {
    private final BibliotecaDAO dao;

    public TelaPrincipal(BibliotecaDAO dao) {
        this.dao = dao;
        EstiloUI.preparar(this, "BibliotecaPersistente | Início", 900, 640);
        setMinimumSize(new Dimension(760, 580));
        JPanel base = new JPanel(new BorderLayout(20, 20)); base.setBackground(EstiloUI.FUNDO);
        base.setBorder(new EmptyBorder(42, 54, 34, 54));

        JPanel topo = new JPanel(); topo.setOpaque(false); topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel nome = new JLabel("BIBLIOTECA"); nome.setFont(new Font("SansSerif", Font.BOLD, 31)); nome.setForeground(EstiloUI.TEXTO);
        JLabel desc = new JLabel("Sistema de gerenciamento com persistência MySQL");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14)); desc.setForeground(EstiloUI.CINZA);
        nome.setAlignmentX(Component.CENTER_ALIGNMENT); desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        topo.add(nome); topo.add(Box.createVerticalStrut(7)); topo.add(desc);
        base.add(topo, BorderLayout.NORTH);

        JPanel opcoes = new JPanel(new GridLayout(3, 1, 0, 16)); opcoes.setOpaque(false);
        JButton livros = menuButton("Gerenciamento de Livros");
        JButton membros = menuButton("Gerenciamento de Membros");
        JButton emprestimos = menuButton("Gerenciamento de Empréstimos");
        livros.addActionListener(e -> new TelaLivros(dao).setVisible(true));
        membros.addActionListener(e -> new TelaMembros(dao).setVisible(true));
        emprestimos.addActionListener(e -> new TelaEmprestimos(dao).setVisible(true));
        opcoes.add(livros); opcoes.add(membros); opcoes.add(emprestimos);
        JPanel centro = new JPanel(new GridBagLayout()); centro.setOpaque(false); centro.add(opcoes);
        base.add(centro, BorderLayout.CENTER);

        String modo = dao.isDemo() ? "MODO DEMONSTRAÇÃO — dados temporários, não gravados no MySQL" :
                "Modo MySQL — cadastros salvos no banco de dados";
        JLabel rodape = new JLabel(modo, SwingConstants.CENTER); rodape.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rodape.setForeground(dao.isDemo() ? new Color(166, 107, 20) : EstiloUI.CINZA);
        base.add(rodape, BorderLayout.SOUTH);
        setContentPane(base);
    }

    private JButton menuButton(String texto) {
        JButton b = new JButton(texto); b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setForeground(Color.WHITE); b.setBackground(new Color(71, 148, 207)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(58, 118, 166)),
                new EmptyBorder(19, 25, 19, 25)));
        return b;
    }
}
