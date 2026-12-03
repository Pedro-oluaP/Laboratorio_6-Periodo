package view;

import model.Livro;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Interface do acervo. A View apenas coleta e apresenta dados. */
public class LivroView extends JPanel {
    public interface Acoes {
        void cadastrar(Livro livro);
        void atualizar(Livro livro);
        void excluir(int id);
        void listar();
        void pesquisar(String termo);
        void consultarId(int id);
    }

    private static final Color NAVY = new Color(21, 42, 68);
    private static final Color BLUE = new Color(37, 99, 160);
    private final JTextField txtId = new JTextField(5);
    private final JTextField txtTitulo = new JTextField(22);
    private final JTextField txtAutor = new JTextField(22);
    private final JTextField txtEditora = new JTextField(22);
    private final JTextField txtAno = new JTextField(8);
    private final JTextField txtIsbn = new JTextField(18);
    private final JTextField txtQuantidade = new JTextField(8);
    private final JTextField txtPesquisa = new JTextField(20);
    private final JTextField txtConsultaId = new JTextField(7);
    private final JLabel lblStatus = new JLabel("Pronto para gerenciar o acervo.");
    private final JLabel lblTotal = new JLabel("0 livros");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Titulo", "Autor", "Editora", "Ano", "ISBN", "Qtd."}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(tableModel);
    private Acoes acoes;

    public LivroView() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(245, 247, 251));
        setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Gerenciamento de livros");
        title.setFont(new Font("SansSerif", Font.BOLD, 25)); title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Cadastre, consulte, pesquise, atualize e remova itens do acervo.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13)); subtitle.setForeground(new Color(100, 116, 139));
        JPanel headings = new JPanel(new BorderLayout(0, 5)); headings.setOpaque(false);
        headings.add(title, BorderLayout.NORTH); headings.add(subtitle, BorderLayout.CENTER);
        heading.add(headings, BorderLayout.WEST); heading.add(lblTotal, BorderLayout.EAST);
        lblTotal.setForeground(BLUE); lblTotal.setFont(new Font("SansSerif", Font.BOLD, 13));
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14)); center.setOpaque(false);
        center.add(criarFormulario(), BorderLayout.NORTH);
        center.add(criarTabela(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        lblStatus.setForeground(new Color(71, 85, 105));
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout(0, 10));
        JLabel title = new JLabel("Dados do livro");
        title.setFont(new Font("SansSerif", Font.BOLD, 15)); title.setForeground(NAVY);
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout()); fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 5, 4, 12); c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        addField(fields, c, 0, 0, "ID", txtId);
        txtId.setEditable(false); txtId.setBackground(new Color(241, 245, 249));
        addField(fields, c, 1, 0, "Titulo", txtTitulo);
        addField(fields, c, 2, 0, "Autor", txtAutor);
        addField(fields, c, 0, 1, "Editora", txtEditora);
        addField(fields, c, 1, 1, "Ano de publicacao", txtAno);
        addField(fields, c, 2, 1, "ISBN", txtIsbn);
        addField(fields, c, 0, 2, "Quantidade disponivel", txtQuantidade);
        card.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); buttons.setOpaque(false);
        JButton cadastrar = primaryButton("Cadastrar livro");
        JButton atualizar = secondaryButton("Atualizar selecionado");
        JButton excluir = dangerButton("Excluir");
        JButton limpar = secondaryButton("Limpar campos");
        cadastrar.addActionListener(e -> executarComFormulario(true));
        atualizar.addActionListener(e -> executarComFormulario(false));
        excluir.addActionListener(e -> {
            try {
                int id = obterIdSelecionado();
                if (JOptionPane.showConfirmDialog(this, "Deseja excluir o livro ID " + id + "?", "Confirmar exclusao", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION && acoes != null) acoes.excluir(id);
            } catch (IllegalArgumentException ex) { mostrarErro(ex.getMessage()); }
        });
        limpar.addActionListener(e -> limparFormulario());
        buttons.add(cadastrar); buttons.add(atualizar); buttons.add(excluir); buttons.add(limpar);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private JPanel criarTabela() {
        JPanel card = cardPanel(); card.setLayout(new BorderLayout(0, 10));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JLabel label = new JLabel("Livros cadastrados"); label.setForeground(NAVY); label.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(label, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0)); actions.setOpaque(false);
        txtPesquisa.setPreferredSize(new Dimension(190, 32));
        JButton pesquisar = primaryButton("Pesquisar titulo/autor");
        pesquisar.addActionListener(e -> { if (acoes != null) acoes.pesquisar(txtPesquisa.getText().trim()); });
        JButton listar = secondaryButton("Listar todos");
        listar.addActionListener(e -> { txtPesquisa.setText(""); if (acoes != null) acoes.listar(); });
        txtConsultaId.setPreferredSize(new Dimension(70, 32));
        JButton consultar = secondaryButton("Consultar ID");
        consultar.addActionListener(e -> {
            try { int id = Integer.parseInt(txtConsultaId.getText().trim()); if (acoes != null) acoes.consultarId(id); }
            catch (NumberFormatException ex) { mostrarErro("Informe um ID numerico para consulta."); }
        });
        actions.add(txtPesquisa); actions.add(pesquisar); actions.add(listar);
        actions.add(new JLabel("ID:")); actions.add(txtConsultaId); actions.add(consultar);
        top.add(actions, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        tabela.setRowHeight(27); tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(239, 244, 249));
        tabela.getTableHeader().setForeground(NAVY);
        tabela.setAutoCreateRowSorter(true);
        int[] larguras = {42, 165, 170, 145, 55, 118, 48};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                int row = tabela.convertRowIndexToModel(tabela.getSelectedRow());
                Livro livro = new Livro(
                        Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0))),
                        String.valueOf(tableModel.getValueAt(row, 1)),
                        String.valueOf(tableModel.getValueAt(row, 2)),
                        String.valueOf(tableModel.getValueAt(row, 3)),
                        Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 4))),
                        String.valueOf(tableModel.getValueAt(row, 5)),
                        Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 6))));
                preencherFormulario(livro);
            }
        });
        card.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return card;
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel(); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return p;
    }

    private void addField(JPanel panel, GridBagConstraints c, int x, int y, String label, JTextField field) {
        JPanel cell = new JPanel(new BorderLayout(0, 4)); cell.setOpaque(false);
        JLabel l = new JLabel(label); l.setFont(new Font("SansSerif", Font.BOLD, 11)); l.setForeground(new Color(71, 85, 105));
        field.setFont(new Font("SansSerif", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        field.setPreferredSize(new Dimension(180, 31));
        cell.add(l, BorderLayout.NORTH); cell.add(field, BorderLayout.CENTER);
        c.gridx = x; c.gridy = y; c.weightx = 1; panel.add(cell, c);
    }

    private JButton primaryButton(String text) { return button(text, BLUE, Color.WHITE); }
    private JButton secondaryButton(String text) { return button(text, new Color(226, 232, 240), NAVY); }
    private JButton dangerButton(String text) { return button(text, new Color(185, 28, 28), Color.WHITE); }
    private JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text); b.setBackground(bg); b.setForeground(fg); b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 11)); b.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return b;
    }

    private void executarComFormulario(boolean novo) {
        try {
            Livro livro = lerFormulario();
            if (acoes != null) {
                if (novo) acoes.cadastrar(livro); else acoes.atualizar(livro);
            }
        } catch (IllegalArgumentException ex) { mostrarErro(ex.getMessage()); }
    }

    private Livro lerFormulario() {
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String editora = txtEditora.getText().trim();
        String isbn = txtIsbn.getText().trim();
        if (titulo.isEmpty() || autor.isEmpty() || editora.isEmpty() || isbn.isEmpty())
            throw new IllegalArgumentException("Preencha titulo, autor, editora e ISBN.");
        try {
            int ano = Integer.parseInt(txtAno.getText().trim());
            int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
            int id = txtId.getText().isBlank() ? 0 : Integer.parseInt(txtId.getText().trim());
            return new Livro(id, titulo, autor, editora, ano, isbn, quantidade);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ano, quantidade e ID devem conter valores numericos.");
        }
    }

    public int obterIdSelecionado() {
        if (txtId.getText().isBlank()) throw new IllegalArgumentException("Selecione um livro na tabela ou consulte pelo ID.");
        try { return Integer.parseInt(txtId.getText().trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("ID invalido."); }
    }

    public void setAcoes(Acoes acoes) { this.acoes = acoes; }

    public void exibirLivros(List<Livro> livros) {
        tableModel.setRowCount(0);
        for (Livro livro : livros) {
            tableModel.addRow(new Object[]{livro.getId(), livro.getTitulo(), livro.getAutor(),
                livro.getEditora(), livro.getAnoPublicacao(), livro.getIsbn(), livro.getQuantidade()});
        }
        lblTotal.setText(livros.size() + (livros.size() == 1 ? " livro" : " livros"));
        lblStatus.setText(livros.size() + " registro(s) exibido(s).");
    }

    public void preencherFormulario(Livro l) {
        txtId.setText(String.valueOf(l.getId())); txtTitulo.setText(l.getTitulo());
        txtAutor.setText(l.getAutor()); txtEditora.setText(l.getEditora());
        txtAno.setText(String.valueOf(l.getAnoPublicacao())); txtIsbn.setText(l.getIsbn());
        txtQuantidade.setText(String.valueOf(l.getQuantidade()));
    }

    public void limparFormulario() {
        txtId.setText(""); txtTitulo.setText(""); txtAutor.setText(""); txtEditora.setText("");
        txtAno.setText(""); txtIsbn.setText(""); txtQuantidade.setText(""); tabela.clearSelection();
        lblStatus.setText("Formulario limpo.");
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Biblioteca", JOptionPane.INFORMATION_MESSAGE);
        lblStatus.setText(mensagem);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atencao", JOptionPane.WARNING_MESSAGE);
        lblStatus.setText(mensagem);
    }

    public void mostrarFalha(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
        lblStatus.setText(mensagem);
    }
}
