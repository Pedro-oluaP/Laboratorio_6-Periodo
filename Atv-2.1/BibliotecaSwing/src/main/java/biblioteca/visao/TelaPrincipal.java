package biblioteca.visao;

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
 *
 * Cada botão abre uma tela e esconde o menu. Quando a tela é fechada
 * (ou o usuário clica em "Voltar ao menu"), o menu reaparece.
 *
 * As telas são criadas uma única vez e reutilizadas (ficam guardadas
 * nos atributos abaixo).
 */
public class TelaPrincipal extends JFrame {

    private final TelaLivros telaLivros;
    private final TelaMembros telaMembros;
    private final TelaEmprestimos telaEmprestimos;

    public TelaPrincipal() {
        super("Sistema de Biblioteca");

        // Cria as telas passando "this": cada uma usa isso para voltar ao menu
        telaLivros = new TelaLivros(this);
        telaMembros = new TelaMembros(this);
        telaEmprestimos = new TelaEmprestimos(this);

        montarTela();
    }

    private void montarTela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE); // fechar o menu encerra o programa
        setSize(380, 340);
        setLocationRelativeTo(null); // centraliza na tela
        setResizable(false);

        // Painel principal com margem
        JPanel painel = new JPanel(new GridLayout(5, 1, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel titulo = new JLabel("Sistema de Biblioteca", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

        JButton btnLivros = new JButton("Livros");
        JButton btnMembros = new JButton("Membros");
        JButton btnEmprestimos = new JButton("Empréstimos");
        JButton btnSair = new JButton("Sair");

        // Cada botão chama o método abrir(...) com a tela correspondente
        btnLivros.addActionListener(e -> abrir(telaLivros));
        btnMembros.addActionListener(e -> abrir(telaMembros));
        btnEmprestimos.addActionListener(e -> abrir(telaEmprestimos));
        btnSair.addActionListener(e -> System.exit(0));

        painel.add(titulo);
        painel.add(btnLivros);
        painel.add(btnMembros);
        painel.add(btnEmprestimos);
        painel.add(btnSair);

        setContentPane(painel);
    }

    /**
     * Mostra a tela escolhida e esconde o menu.
     * O método atualizar() recarrega a tabela/combos com os dados atuais.
     */
    private void abrir(TelaBase tela) {
        tela.atualizar();
        tela.setVisible(true);
        setVisible(false);
    }
}
