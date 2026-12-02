package banco.visao;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * MENU PRINCIPAL: a navegação entre as telas é feita pelos botões daqui.
 * Cada botão abre uma tela e esconde o menu; ao voltar, o menu reaparece.
 * As telas são criadas uma única vez e reutilizadas.
 *
 * Aluno: NOME DO ALUNO
 */
public class TelaPrincipal extends JFrame {

    private final TelaClientes telaClientes;
    private final TelaContas telaContas;
    private final TelaOperacoes telaOperacoes;
    private final TelaExtrato telaExtrato;

    public TelaPrincipal() {
        super("Sistema Bancário");
        // Passa "this" para cada tela saber a qual menu deve voltar
        telaClientes = new TelaClientes(this);
        telaContas = new TelaContas(this);
        telaOperacoes = new TelaOperacoes(this);
        telaExtrato = new TelaExtrato(this);
        montarTela();
    }

    private void montarTela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE); // fechar o menu encerra o programa
        setSize(380, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new GridLayout(6, 1, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel titulo = new JLabel("Sistema Bancário", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

        JButton btnClientes = new JButton("Clientes");
        JButton btnContas = new JButton("Contas");
        JButton btnOperacoes = new JButton("Operações (depósito, saque, transferência)");
        JButton btnExtrato = new JButton("Extrato");
        JButton btnSair = new JButton("Sair");

        btnClientes.addActionListener(e -> abrir(telaClientes));
        btnContas.addActionListener(e -> abrir(telaContas));
        btnOperacoes.addActionListener(e -> abrir(telaOperacoes));
        btnExtrato.addActionListener(e -> abrir(telaExtrato));
        btnSair.addActionListener(e -> System.exit(0));

        painel.add(titulo);
        painel.add(btnClientes);
        painel.add(btnContas);
        painel.add(btnOperacoes);
        painel.add(btnExtrato);
        painel.add(btnSair);
        setContentPane(painel);
    }

    /** Recarrega os dados da tela, mostra-a e esconde o menu. */
    private void abrir(TelaBase tela) {
        tela.atualizar();
        tela.setVisible(true);
        setVisible(false);
    }
}
