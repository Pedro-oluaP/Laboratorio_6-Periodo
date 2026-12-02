package biblioteca.visao;

import biblioteca.dados.Biblioteca;
import biblioteca.modelo.Membro;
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
 * TELA DE MEMBROS: cadastra, lista e remove membros da biblioteca.
 *
 * Funciona igual à tela de Livros:
 *  - "Cadastrar" -> Biblioteca.cadastrarMembro(...) cria um objeto Membro
 *    e o guarda no ArrayList de membros;
 *  - a tabela é montada com os getters de Membro (getNome, getEmail...);
 *  - "Remover" -> Biblioteca.removerMembro(...), que recusa a remoção se o
 *    membro ainda tiver livro emprestado.
 */
public class TelaMembros extends TelaBase {

    private final Biblioteca biblioteca = Biblioteca.getInstancia();

    private final JTextField txtNome = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final DefaultTableModel modeloTabela =
            criarModeloTabela("ID", "Nome", "E-mail");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaMembros(TelaPrincipal menu) {
        super("Membros", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(640, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Formulário ----------
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Novo membro"));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);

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

        // ---------- Tabela ----------
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    private void cadastrar() {
        String nome = txtNome.getText().trim();
        String email = txtEmail.getText().trim();

        if (nome.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha o nome e o e-mail.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Informe um e-mail válido.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Chamada ao modelo: cria o Membro e o guarda no ArrayList
        biblioteca.cadastrarMembro(nome, email);

        txtNome.setText("");
        txtEmail.setText("");
        atualizar();
    }

    private void remover() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um membro na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Membro membro = biblioteca.getMembros().get(linha);

        if (!biblioteca.removerMembro(membro)) {
            JOptionPane.showMessageDialog(this,
                    "Este membro possui livro emprestado e não pode ser removido.",
                    "Não foi possível remover", JOptionPane.ERROR_MESSAGE);
            return;
        }
        atualizar();
    }

    /** Preenche a tabela com o conteúdo atual do ArrayList de membros. */
    @Override
    public void atualizar() {
        modeloTabela.setRowCount(0);
        for (Membro m : biblioteca.getMembros()) {
            modeloTabela.addRow(new Object[]{m.getId(), m.getNome(), m.getEmail()});
        }
    }
}
