package banco.visao;

import banco.dados.Banco;
import banco.modelo.Cliente;
import banco.modelo.Conta;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * TELA DE CONTAS: abre contas (corrente ou poupança) para clientes cadastrados.
 *
 * Ligação com o modelo: o combo de clientes guarda objetos Cliente; "Abrir
 * conta" chama Banco.abrirConta(...), que cria um ContaCorrente ou uma
 * ContaPoupanca (ambas são do tipo Conta) e a guarda no ArrayList.
 *
 * Aluno: NOME DO ALUNO
 */
public class TelaContas extends TelaBase {

    private final Banco banco = Banco.getInstancia();

    private final JComboBox<Cliente> cmbClientes = new JComboBox<>();
    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{"Conta Corrente", "Conta Poupança"});
    private final DefaultTableModel modeloTabela =
            criarModeloTabela("Número", "Titular", "Tipo", "Saldo");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaContas(TelaPrincipal menu) {
        super("Contas", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(650, 440);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Nova conta"));
        form.add(new JLabel("Cliente:"));
        form.add(cmbClientes);
        form.add(new JLabel("Tipo de conta:"));
        form.add(cmbTipo);

        JButton btnAbrir = new JButton("Abrir conta");
        JButton btnVoltar = new JButton("Voltar ao menu");
        btnAbrir.addActionListener(e -> abrirConta());
        btnVoltar.addActionListener(e -> voltar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botoes.add(btnAbrir);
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

    private void abrirConta() {
        Cliente cliente = (Cliente) cmbClientes.getSelectedItem();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um cliente antes de abrir uma conta.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean poupanca = cmbTipo.getSelectedIndex() == 1;
        Conta conta = banco.abrirConta(cliente, poupanca);
        JOptionPane.showMessageDialog(this,
                "Conta aberta com sucesso! Número: " + conta.getNumero(),
                "Conta criada", JOptionPane.INFORMATION_MESSAGE);
        atualizar();
    }

    @Override
    public void atualizar() {
        cmbClientes.removeAllItems();
        for (Cliente c : banco.getClientes()) {
            cmbClientes.addItem(c);
        }
        modeloTabela.setRowCount(0);
        for (Conta c : banco.getContas()) {
            modeloTabela.addRow(new Object[]{
                c.getNumero(), c.getTitular().getNome(), c.getTipo(),
                Formatador.moeda(c.getSaldo())});
        }
    }
}
