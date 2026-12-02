package biblioteca.visao;

import biblioteca.dados.Biblioteca;
import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.Livro;
import biblioteca.modelo.Membro;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * TELA DE EMPRÉSTIMOS: registra empréstimos, lista o histórico e registra devoluções.
 *
 * Esta é a tela que mais usa as outras classes do modelo juntas:
 *  - o combo de membros é preenchido com os objetos Membro do ArrayList;
 *  - o combo de livros mostra apenas os Livros disponíveis;
 *  - "Registrar" chama Biblioteca.registrarEmprestimo(livro, membro, dias),
 *    que cria o Emprestimo e marca o Livro como indisponível;
 *  - "Registrar devolução" chama Biblioteca.devolver(...), que grava a data
 *    de devolução e libera o Livro novamente.
 */
public class TelaEmprestimos extends TelaBase {

    private final Biblioteca biblioteca = Biblioteca.getInstancia();

    // Formato de data exibido na tabela (dia/mês/ano)
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // JComboBox<Membro> guarda objetos Membro; o texto exibido vem do toString()
    private final JComboBox<Membro> cmbMembros = new JComboBox<>();
    private final JComboBox<Livro> cmbLivros = new JComboBox<>();
    // Prazo em dias: valor inicial 7, mínimo 1, máximo 60, passo 1
    private final JSpinner spnDias = new JSpinner(new SpinnerNumberModel(7, 1, 60, 1));

    private final DefaultTableModel modeloTabela = criarModeloTabela(
            "ID", "Livro", "Membro", "Empréstimo", "Devolver até", "Devolvido em");
    private final JTable tabela = new JTable(modeloTabela);

    public TelaEmprestimos(TelaPrincipal menu) {
        super("Empréstimos", menu);
        montarTela();
    }

    private void montarTela() {
        setSize(780, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Formulário ----------
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        form.add(new JLabel("Membro:"));
        form.add(cmbMembros);
        form.add(new JLabel("Livro (somente disponíveis):"));
        form.add(cmbLivros);
        form.add(new JLabel("Prazo (dias):"));
        form.add(spnDias);

        JButton btnRegistrar = new JButton("Registrar empréstimo");
        JButton btnDevolver = new JButton("Registrar devolução");
        JButton btnVoltar = new JButton("Voltar ao menu");

        btnRegistrar.addActionListener(e -> registrar());
        btnDevolver.addActionListener(e -> devolver());
        btnVoltar.addActionListener(e -> voltar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        botoes.add(btnRegistrar);
        botoes.add(btnDevolver);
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

    /** Registra o empréstimo do livro escolhido para o membro escolhido. */
    private void registrar() {
        // getSelectedItem() devolve o objeto selecionado (ou null se o combo estiver vazio)
        Membro membro = (Membro) cmbMembros.getSelectedItem();
        Livro livro = (Livro) cmbLivros.getSelectedItem();

        if (membro == null || livro == null) {
            JOptionPane.showMessageDialog(this,
                    "É preciso ter ao menos um membro cadastrado e um livro disponível.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int dias = (Integer) spnDias.getValue();

        // Chamada ao modelo: cria o Emprestimo e marca o Livro como indisponível
        biblioteca.registrarEmprestimo(livro, membro, dias);
        atualizar();
    }

    /** Registra a devolução do empréstimo selecionado na tabela. */
    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um empréstimo na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Emprestimo emprestimo = biblioteca.getEmprestimos().get(linha);

        if (!emprestimo.isAtivo()) {
            JOptionPane.showMessageDialog(this,
                    "Este livro já foi devolvido.", "Atenção", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        biblioteca.devolver(emprestimo);
        atualizar();
    }

    /** Recarrega os combos (membros e livros disponíveis) e a tabela de empréstimos. */
    @Override
    public void atualizar() {
        // Combos
        cmbMembros.removeAllItems();
        for (Membro m : biblioteca.getMembros()) {
            cmbMembros.addItem(m);
        }
        cmbLivros.removeAllItems();
        for (Livro l : biblioteca.getLivrosDisponiveis()) {
            cmbLivros.addItem(l);
        }

        // Tabela
        modeloTabela.setRowCount(0);
        for (Emprestimo e : biblioteca.getEmprestimos()) {
            // Se ainda não foi devolvido, mostra um traço no lugar da data
            String devolvidoEm = e.isAtivo() ? "-" : e.getDataDevolucao().format(FORMATO);
            modeloTabela.addRow(new Object[]{
                e.getId(),
                e.getLivro().getTitulo(),
                e.getMembro().getNome(),
                e.getDataEmprestimo().format(FORMATO),
                e.getDataPrevista().format(FORMATO),
                devolvidoEm
            });
        }
    }
}
