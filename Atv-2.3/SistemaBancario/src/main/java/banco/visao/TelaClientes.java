package banco.visao;

import banco.dados.Banco;
import banco.modelo.Cliente;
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
import javax.swing.table.DefaultTableModel;

/**
 * TELA DE CLIENTES: cadastra e lista clientes.
 *
 * Ligação com o modelo: "Cadastrar" lê os campos e chama
 * Banco.cadastrarCliente(...), que cria um objeto Cliente e o guarda no
 * ArrayList. A tabela é preenchida percorrendo esse ArrayList e lendo cada
 * Cliente pelos getters.
 *
 * Aluno: NOME DO ALUNO
 */
public class TelaClientes extends TelaBase {

    private final Banco banco = Banco.getInstancia();

    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final DefaultTableModel modeloTabela =
            criarModeloTabela("Nome", "CPF", "Nº de contas");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaClientes(TelaPrincipal menu) {
        super("Clientes", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(600, 440);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Novo cliente"));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("CPF (11 dígitos):"));
        form.add(txtCpf);

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnVoltar = new JButton("Voltar ao menu");
        btnCadastrar.addActionListener(e -> cadastrar());
        btnVoltar.addActionListener(e -> voltar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botoes.add(btnCadastrar);
        botoes.add(btnVoltar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topo.add(form, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    private void cadastrar() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty() || txtCpf.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome e o CPF.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            // Chamada ao modelo: valida o CPF e guarda o Cliente no ArrayList
            banco.cadastrarCliente(nome, txtCpf.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        txtNome.setText("");
        txtCpf.setText("");
        atualizar();
    }

    @Override
    public void atualizar() {
        modeloTabela.setRowCount(0);
        for (Cliente c : banco.getClientes()) {
            modeloTabela.addRow(new Object[]{
                c.getNome(), c.getCpfFormatado(), banco.contarContas(c)});
        }
    }
}
