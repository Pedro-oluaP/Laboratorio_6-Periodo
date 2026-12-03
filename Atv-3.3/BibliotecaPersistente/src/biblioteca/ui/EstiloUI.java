package biblioteca.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

/** Componentes visuais compartilhados para manter as telas consistentes. */
final class EstiloUI {
    static final Color FUNDO = new Color(245, 247, 251);
    static final Color AZUL = new Color(50, 126, 190);
    static final Color TEXTO = new Color(36, 52, 73);
    static final Color CINZA = new Color(104, 119, 137);
    private EstiloUI() { }

    static void preparar(JFrame frame, String titulo, int largura, int altura) {
        frame.setTitle(titulo);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setSize(largura, altura);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(FUNDO);
        frame.setMinimumSize(new Dimension(820, 560));
    }

    static JPanel cabecalho(String titulo, String subtitulo) {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo); t.setFont(new Font("SansSerif", Font.BOLD, 25)); t.setForeground(TEXTO);
        JLabel s = new JLabel(subtitulo); s.setFont(new Font("SansSerif", Font.PLAIN, 13)); s.setForeground(CINZA);
        t.setAlignmentX(Component.LEFT_ALIGNMENT); s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(5)); p.add(s); p.setBorder(new EmptyBorder(0, 0, 14, 0));
        return p;
    }

    static JButton botao(String texto, boolean destaque) {
        JButton b = new JButton(texto); b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBackground(destaque ? AZUL : Color.WHITE); b.setForeground(destaque ? Color.WHITE : TEXTO);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(destaque ? AZUL : new Color(210, 218, 228)),
                new EmptyBorder(9, 15, 9, 15)));
        return b;
    }

    static void configurarTabela(JTable tabela) {
        tabela.setRowHeight(30); tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.setForeground(TEXTO); tabela.setSelectionBackground(new Color(218, 234, 249));
        tabela.setSelectionForeground(TEXTO); tabela.setGridColor(new Color(230, 234, 240));
        tabela.setFillsViewportHeight(true); tabela.setAutoCreateRowSorter(true);
        JTableHeader h = tabela.getTableHeader(); h.setFont(new Font("SansSerif", Font.BOLD, 12));
        h.setBackground(new Color(232, 239, 247)); h.setForeground(TEXTO); h.setReorderingAllowed(false);
    }

    static JPanel cartao() {
        JPanel p = new JPanel(new BorderLayout(8, 8)); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(224, 230, 238)),
                new EmptyBorder(16, 16, 16, 16)));
        return p;
    }

    static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto); l.setForeground(TEXTO); l.setFont(new Font("SansSerif", Font.BOLD, 12)); return l;
    }

    static JTextField campo() {
        JTextField f = new JTextField(); f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205, 214, 225)),
                new EmptyBorder(7, 9, 7, 9))); return f;
    }
}
