package biblioteca.visao;

import biblioteca.dados.Biblioteca;
import biblioteca.modelo.Livro;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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

/**
 * TELA DE LIVROS: cadastra, lista e remove livros.
 *
 * Como a tela se conecta ao modelo:
 *  - ao clicar em "Cadastrar", lê os campos e chama
 *    Biblioteca.cadastrarLivro(...), que cria um objeto Livro (modelo)
 *    e o guarda no ArrayList;
 *  - a tabela (JTable) é preenchida percorrendo esse ArrayList e usando
 *    os GETTERS de Livro (getTitulo, getAutor...);
 *  - "Remover" pega a linha selecionada e chama Biblioteca.removerLivro(...).
 */
public class TelaLivros extends TelaBase {

    // Acesso aos dados compartilhados (ArrayLists)
    private final Biblioteca biblioteca = Biblioteca.getInstancia();

    // Componentes que precisamos acessar em mais de um método
    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtAutor = new JTextField();
    private final JTextField txtAno = new JTextField();
    private final DefaultTableModel modeloTabela =
            criarModeloTabela("ID", "Título", "Autor", "Ano", "Situação");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaLivros(TelaPrincipal menu) {
        super("Livros", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(640, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Formulário (parte de cima) ----------
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Novo livro"));
        form.add(new JLabel("Título:"));
        form.add(txtTitulo);
        form.add(new JLabel("Autor:"));
        form.add(txtAutor);
        form.add(new JLabel("Ano de publicação:"));
        form.add(txtAno);

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnRemover = new JButton("Remover selecionado");
        JButton btnVoltar = new JButton("Voltar ao menu");

        btnCadastrar.addActionListener(e -> cadastrar());
        btnRemover.addActionListener(e -> remover());
        btnVoltar.addActionListener(e -> voltar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botoes.add(btnCadastrar);
        botoes.add(btnRemover);
        botoes.add(btnVoltar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        // ---------- Tabela (centro) ----------
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    /** Lê o formulário, valida e cadastra o livro. */
    private void cadastrar() {
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();

        if (titulo.isEmpty() || autor.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha o título e o autor.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int ano;
        try {
            ano = Integer.parseInt(txtAno.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "O ano deve ser um número inteiro (ex.: 1999).",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Chamada ao modelo: cria o Livro e o guarda no ArrayList
        biblioteca.cadastrarLivro(titulo, autor, ano);

        // Limpa o formulário e recarrega a tabela
        txtTitulo.setText("");
        txtAutor.setText("");
        txtAno.setText("");
        atualizar();
    }

    /** Remove o livro da linha selecionada (se não estiver emprestado). */
    private void remover() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um livro na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // A linha da tabela tem a mesma posição do livro no ArrayList
        Livro livro = biblioteca.getLivros().get(linha);

        if (!biblioteca.removerLivro(livro)) {
            JOptionPane.showMessageDialog(this,
                    "Este livro está emprestado e não pode ser removido.",
                    "Não foi possível remover", JOptionPane.ERROR_MESSAGE);
            return;
        }
        atualizar();
    }

    /** Preenche a tabela com o conteúdo atual do ArrayList de livros. */
    @Override
    public void atualizar() {
        modeloTabela.setRowCount(0); // apaga as linhas atuais
        for (Livro l : biblioteca.getLivros()) {
            modeloTabela.addRow(new Object[]{
                l.getId(),
                l.getTitulo(),
                l.getAutor(),
                l.getAno(),
                l.isDisponivel() ? "Disponível" : "Emprestado"
            });
        }
    }
}
