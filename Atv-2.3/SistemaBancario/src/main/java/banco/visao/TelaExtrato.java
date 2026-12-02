package banco.visao;

import banco.dados.Banco;
import banco.modelo.Conta;
import banco.modelo.Transacao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * TELA DE EXTRATO: mostra as movimentações e o saldo da conta escolhida.
 *
 * Ligação com o modelo: percorre o ArrayList de Transacao da conta
 * (conta.getExtrato()) e lê cada uma pelos getters.
 *
 * Aluno: NOME DO ALUNO
 */
public class TelaExtrato extends TelaBase {

    private final Banco banco = Banco.getInstancia();

    private final JComboBox<Conta> cmbConta = new JComboBox<>();
    private final JLabel lblSaldo = new JLabel("Saldo atual: -");
    private final DefaultTableModel modeloTabela =
            criarModeloTabela("Data/hora", "Descrição", "Valor", "Saldo após");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaExtrato(TelaPrincipal menu) {
        super("Extrato", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(720, 440);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JButton btnVoltar = new JButton("Voltar ao menu");
        btnVoltar.addActionListener(e -> voltar());
        // Ao trocar a conta no combo, o extrato é recarregado
        cmbConta.addActionListener(e -> carregarExtrato());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topo.add(new JLabel("Conta:"));
        topo.add(cmbConta);
        topo.add(lblSaldo);
        topo.add(btnVoltar);

        // Coluna "Descrição" mais larga, pois guarda textos longos
        tabela.getColumnModel().getColumn(1).setPreferredWidth(320);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    private void carregarExtrato() {
        modeloTabela.setRowCount(0);
        Conta conta = (Conta) cmbConta.getSelectedItem();
        if (conta == null) {
            lblSaldo.setText("Saldo atual: -");
            return;
        }
        lblSaldo.setText("Saldo atual: " + Formatador.moeda(conta.getSaldo()));
        for (Transacao t : conta.getExtrato()) {
            modeloTabela.addRow(new Object[]{
                t.getData().format(Formatador.DATA_HORA),
                t.getDescricao(),
                Formatador.moeda(t.getValor()),
                Formatador.moeda(t.getSaldoApos())});
        }
    }

    @Override
    public void atualizar() {
        Conta selecionada = (Conta) cmbConta.getSelectedItem();
        cmbConta.removeAllItems();
        for (Conta c : banco.getContas()) {
            cmbConta.addItem(c);
        }
        if (selecionada != null) {
            cmbConta.setSelectedItem(selecionada);
        }
        carregarExtrato();
    }
}
