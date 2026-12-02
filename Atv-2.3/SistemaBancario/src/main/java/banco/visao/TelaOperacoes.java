package banco.visao;

import banco.dados.Banco;
import banco.modelo.Conta;
import banco.modelo.ContaPoupanca;
import banco.modelo.SaldoInsuficienteException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * TELA DE OPERAÇÕES: depositar, sacar, transferir e aplicar rendimento.
 *
 * Ligação com o modelo: os combos guardam objetos Conta. Cada botão chama o
 * método correspondente do objeto escolhido (conta.depositar(...),
 * conta.sacar(...), conta.transferir(...)). As regras (valor positivo, saldo
 * suficiente) ficam no modelo; a tela apenas mostra a mensagem de erro caso
 * o modelo lance uma exceção.
 *
 * Aluno: NOME DO ALUNO
 */
public class TelaOperacoes extends TelaBase {

    /** Descreve uma operação que recebe a conta escolhida e o valor digitado. */
    private interface Operacao {
        void executar(Conta conta, double valor) throws SaldoInsuficienteException;
    }

    private final Banco banco = Banco.getInstancia();

    private final JComboBox<Conta> cmbOrigem = new JComboBox<>();
    private final JComboBox<Conta> cmbDestino = new JComboBox<>();
    private final JLabel lblSaldo = new JLabel("Saldo: -");
    private final JTextField txtValor = new JTextField();

    public TelaOperacoes(TelaPrincipal menu) {
        super("Operações", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(560, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Operação"));
        form.add(new JLabel("Conta:"));
        form.add(cmbOrigem);
        form.add(new JLabel("Saldo disponível:"));
        form.add(lblSaldo);
        form.add(new JLabel("Valor (R$):"));
        form.add(txtValor);
        form.add(new JLabel("Conta de destino (transferência):"));
        form.add(cmbDestino);

        JButton btnDepositar = new JButton("Depositar");
        JButton btnSacar = new JButton("Sacar");
        JButton btnTransferir = new JButton("Transferir");
        JButton btnRendimento = new JButton("Aplicar rendimento 0,5% (poupança)");
        JButton btnVoltar = new JButton("Voltar ao menu");

        // Cada botão chama executar(...) passando, em uma expressão lambda,
        // o que deve ser feito com a conta e o valor.
        btnDepositar.addActionListener(e -> executar((conta, valor) -> conta.depositar(valor)));
        btnSacar.addActionListener(e -> executar((conta, valor) -> conta.sacar(valor)));
        btnTransferir.addActionListener(e -> transferir());
        btnRendimento.addActionListener(e -> aplicarRendimento());
        btnVoltar.addActionListener(e -> voltar());

        // Mostra o saldo sempre que a conta selecionada mudar
        cmbOrigem.addActionListener(e -> mostrarSaldo());

        JPanel botoes = new JPanel(new GridLayout(3, 2, 10, 10));
        botoes.add(btnDepositar);
        botoes.add(btnSacar);
        botoes.add(btnTransferir);
        botoes.add(btnRendimento);
        botoes.add(btnVoltar);

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centro.add(form, BorderLayout.NORTH);
        centro.add(botoes, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    /**
     * Executa depósito ou saque: lê o valor, chama a operação no modelo
     * e trata os erros (valor inválido, saldo insuficiente).
     */
    private void executar(Operacao operacao) {
        Conta conta = (Conta) cmbOrigem.getSelectedItem();
        Double valor = lerValor();
        if (conta == null || valor == null) {
            return;
        }
        try {
            operacao.executar(conta, valor);
            sucesso();
        } catch (SaldoInsuficienteException ex) {
            erroSaldo(conta, ex);
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void transferir() {
        Conta origem = (Conta) cmbOrigem.getSelectedItem();
        Conta destino = (Conta) cmbDestino.getSelectedItem();
        Double valor = lerValor();
        if (origem == null || valor == null) {
            return;
        }
        if (destino == null) {
            aviso("Escolha a conta de destino.");
            return;
        }
        try {
            origem.transferir(destino, valor);
            sucesso();
        } catch (SaldoInsuficienteException ex) {
            erroSaldo(origem, ex);
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void aplicarRendimento() {
        Conta conta = (Conta) cmbOrigem.getSelectedItem();
        if (conta == null) {
            aviso("Selecione uma conta.");
            return;
        }
        // instanceof: só a poupança tem o método aplicarRendimento
        if (!(conta instanceof ContaPoupanca)) {
            aviso("O rendimento só se aplica a contas poupança.");
            return;
        }
        try {
            ((ContaPoupanca) conta).aplicarRendimento(0.005);
            sucesso();
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    /** Lê o valor digitado; devolve null (e avisa) se for inválido. */
    private Double lerValor() {
        try {
            return Formatador.lerValor(txtValor.getText());
        } catch (NumberFormatException ex) {
            aviso("Digite um valor numérico válido (ex.: 150,00).");
            return null;
        }
    }

    private void sucesso() {
        JOptionPane.showMessageDialog(this, "Operação realizada com sucesso!",
                "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        txtValor.setText("");
        atualizar();
    }

    private void erroSaldo(Conta conta, SaldoInsuficienteException ex) {
        JOptionPane.showMessageDialog(this,
                ex.getMessage() + "\nDisponível para saque: "
                + Formatador.moeda(conta.getLimiteSaque()),
                "Operação negada", JOptionPane.ERROR_MESSAGE);
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarSaldo() {
        Conta conta = (Conta) cmbOrigem.getSelectedItem();
        lblSaldo.setText(conta == null ? "-" : Formatador.moeda(conta.getSaldo()));
    }

    /** Recarrega os combos de contas, mantendo a conta que estava selecionada. */
    @Override
    public void atualizar() {
        Conta selecionada = (Conta) cmbOrigem.getSelectedItem();

        cmbOrigem.removeAllItems();
        cmbDestino.removeAllItems();
        for (Conta c : banco.getContas()) {
            cmbOrigem.addItem(c);
            cmbDestino.addItem(c);
        }
        if (selecionada != null) {
            cmbOrigem.setSelectedItem(selecionada);
        }
        mostrarSaldo();
    }
}
