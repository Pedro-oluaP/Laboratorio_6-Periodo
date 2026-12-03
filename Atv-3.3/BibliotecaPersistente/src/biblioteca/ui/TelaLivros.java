package biblioteca.ui;

import biblioteca.dao.BibliotecaDAO;
import biblioteca.model.Livro;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** CRUD de livros; os eventos dos botões chamam a camada BibliotecaDAO. */
public class TelaLivros extends JFrame {
    private final BibliotecaDAO dao;
    private final JTextField titulo = EstiloUI.campo(), autor = EstiloUI.campo(), ano = EstiloUI.campo(), isbn = EstiloUI.campo();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Título", "Autor", "Ano", "ISBN"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final JLabel status = new JLabel("Selecione um livro na tabela para editar ou remover.");
    private Integer idSelecionado = null;

    public TelaLivros(BibliotecaDAO dao) {
        this.dao = dao; EstiloUI.preparar(this, "Gerenciamento de Livros", 1080, 720);
        JPanel base = new JPanel(new BorderLayout(0, 13)); base.setBackground(EstiloUI.FUNDO); base.setBorder(new EmptyBorder(24, 28, 20, 28));
        base.add(EstiloUI.cabecalho("Gerenciamento de Livros", "Cadastre, edite, remova e consulte os livros do acervo."), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 13)); centro.setOpaque(false);
        JPanel formulario = EstiloUI.cartao(); formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(224,230,238)), "Dados do livro"), new EmptyBorder(12, 12, 12, 12)));
        JPanel campos = new JPanel(new GridLayout(2, 4, 12, 8)); campos.setOpaque(false);
        campos.add(labelField("Título", titulo)); campos.add(labelField("Autor", autor));
        campos.add(labelField("Ano", ano)); campos.add(labelField("ISBN", isbn)); formulario.add(campos, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3)); acoes.setOpaque(false);
        JButton inserir = EstiloUI.botao("Inserir Livro", true), editar = EstiloUI.botao("Editar selecionado", false),
                remover = EstiloUI.botao("Remover selecionado", false), listar = EstiloUI.botao("Listar / Atualizar", false), limpar = EstiloUI.botao("Limpar", false);
        acoes.add(inserir); acoes.add(editar); acoes.add(remover); acoes.add(listar); acoes.add(limpar); formulario.add(acoes, BorderLayout.SOUTH);
        centro.add(formulario, BorderLayout.NORTH);
        EstiloUI.configurarTabela(tabela); tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        JScrollPane scroll = new JScrollPane(tabela); scroll.setBorder(BorderFactory.createLineBorder(new Color(224,230,238)));
        JPanel listagem = EstiloUI.cartao(); listagem.add(new JLabel("Livros cadastrados"), BorderLayout.NORTH); listagem.add(scroll, BorderLayout.CENTER);
        centro.add(listagem, BorderLayout.CENTER); base.add(centro, BorderLayout.CENTER);
        status.setForeground(EstiloUI.CINZA); status.setBorder(new EmptyBorder(2, 3, 0, 3)); base.add(status, BorderLayout.SOUTH);
        setContentPane(base);

        inserir.addActionListener(e -> executar(() -> { validar(); dao.inserirLivro(titulo.getText().trim(), autor.getText().trim(), lerAno(), isbn.getText().trim()); limpar(); carregar(); mensagem("Livro cadastrado com sucesso."); }));
        editar.addActionListener(e -> executar(() -> { exigirSelecao(); validar(); dao.atualizarLivro(idSelecionado, titulo.getText().trim(), autor.getText().trim(), lerAno(), isbn.getText().trim()); limpar(); carregar(); mensagem("Livro atualizado com sucesso."); }));
        remover.addActionListener(e -> executar(() -> { exigirSelecao(); if (JOptionPane.showConfirmDialog(this, "Remover o livro selecionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) { dao.excluirLivro(idSelecionado); limpar(); carregar(); mensagem("Livro removido."); } }));
        listar.addActionListener(e -> carregar()); limpar.addActionListener(e -> limpar());
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) preencherSelecao(); });
        carregar();
    }

    private JPanel labelField(String texto, JTextField campo) {
        JPanel p = new JPanel(new BorderLayout(0, 5)); p.setOpaque(false); p.add(EstiloUI.rotulo(texto), BorderLayout.NORTH); p.add(campo, BorderLayout.CENTER); return p;
    }
    private void validar() {
        if (titulo.getText().isBlank()) throw new IllegalArgumentException("Informe o título do livro.");
        if (titulo.getText().trim().length() > 255 || autor.getText().trim().length() > 200 || isbn.getText().trim().length() > 50)
            throw new IllegalArgumentException("Verifique o tamanho dos campos (título 255, autor 200, ISBN 50 caracteres).");
        lerAno();
    }
    private Integer lerAno() {
        String s = ano.getText().trim(); if (s.isEmpty()) return null;
        try { int v = Integer.parseInt(s); if (v < 0 || v > 9999) throw new NumberFormatException(); return v; }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("O ano deve ser um número inteiro válido."); }
    }
    private void exigirSelecao() { if (idSelecionado == null) throw new IllegalArgumentException("Selecione um livro na tabela."); }
    private void preencherSelecao() {
        int r = tabela.getSelectedRow(); if (r < 0) return; r = tabela.convertRowIndexToModel(r);
        idSelecionado = (Integer) modelo.getValueAt(r, 0); titulo.setText(String.valueOf(modelo.getValueAt(r,1)));
        autor.setText(valor(modelo.getValueAt(r,2))); ano.setText(valor(modelo.getValueAt(r,3))); isbn.setText(valor(modelo.getValueAt(r,4)));
        mensagem("Livro " + idSelecionado + " selecionado.");
    }
    private String valor(Object o) { return o == null ? "" : o.toString(); }
    private void carregar() {
        try { modelo.setRowCount(0); for (Livro l : dao.listarLivros()) modelo.addRow(new Object[]{l.getId(),l.getTitulo(),l.getAutor(),l.getAno(),l.getIsbn()}); mensagem(modelo.getRowCount()+" livro(s) listado(s)."); }
        catch (SQLException ex) { erro(ex); }
    }
    private void limpar() { idSelecionado=null; tabela.clearSelection(); titulo.setText(""); autor.setText(""); ano.setText(""); isbn.setText(""); }
    private void executar(Acao acao) { try { acao.executar(); } catch (Exception ex) { erro(ex); } }
    private void erro(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE); mensagem("Operação não concluída."); }
    private void mensagem(String s) { status.setText(s); }
    @FunctionalInterface private interface Acao { void executar() throws Exception; }
}
