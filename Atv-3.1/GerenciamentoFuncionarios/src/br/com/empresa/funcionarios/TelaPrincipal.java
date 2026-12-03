package br.com.empresa.funcionarios;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/** Tela principal com cadastro, listagem, atualização e exclusão. */
public class TelaPrincipal extends JFrame {
    private final FuncionarioDAO dao = new FuncionarioDAO();
    private final JTextField txtId = new JTextField(9);
    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtCargo = new JTextField(25);
    private final JTextField txtData = new JTextField(12);
    private final JTextField txtSalario = new JTextField(12);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Cargo", "Data de contratação", "Salário (R$)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final JLabel status = new JLabel("Pronto para começar.");

    public TelaPrincipal() {
        super("Gestão de Funcionários | Empresa RH");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 650));
        setSize(1120, 740);
        setLocationRelativeTo(null);
        montarInterface();
        configurarEventos();
        if (FuncionarioDAO.isModoDemo()) {
            status.setText("MODO DEMONSTRAÇÃO: dados temporários em memória (não são gravados no MySQL).");
        } else {
            carregarFuncionariosSilencioso();
        }
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout(18, 18));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 22, 16, 22));
        raiz.setBackground(new Color(245, 247, 251));
        setContentPane(raiz);

        JPanel cabecalho = new JPanel(new BorderLayout(4, 4));
        cabecalho.setOpaque(false);
        JLabel titulo = new JLabel("Gerenciamento de Funcionários");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setForeground(new Color(25, 43, 70));
        JLabel subtitulo = new JLabel("Cadastro, consulta, atualização e exclusão de registros");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(100, 112, 130));
        cabecalho.add(titulo, BorderLayout.NORTH);
        cabecalho.add(subtitulo, BorderLayout.SOUTH);
        raiz.add(cabecalho, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        raiz.add(centro, BorderLayout.CENTER);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 228, 237)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 7, 5, 7);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;

        JLabel secao = new JLabel("DADOS DO FUNCIONÁRIO");
        secao.setFont(new Font("SansSerif", Font.BOLD, 12));
        secao.setForeground(new Color(63, 91, 130));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        formulario.add(secao, c);

        txtId.setEditable(false);
        txtId.setBackground(new Color(241, 244, 248));
        adicionarCampo(formulario, c, "ID", txtId, 0, 1);
        adicionarCampo(formulario, c, "Nome completo", txtNome, 1, 1);
        adicionarCampo(formulario, c, "Cargo", txtCargo, 2, 1);
        adicionarCampo(formulario, c, "Data de contratação (AAAA-MM-DD)", txtData, 0, 3);
        adicionarCampo(formulario, c, "Salário (ex.: 3500,00)", txtSalario, 1, 3);

        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 9, 3));
        botoes.setOpaque(false);
        JButton btnInserir = botao("Inserir funcionário", new Color(31, 126, 84), Color.WHITE);
        btnInserir.setActionCommand("INSERIR");
        JButton btnAtualizar = botao("Atualizar selecionado", new Color(46, 95, 160), Color.WHITE);
        btnAtualizar.setActionCommand("ATUALIZAR");
        JButton btnExcluir = botao("Excluir selecionado", new Color(183, 64, 64), Color.WHITE);
        btnExcluir.setActionCommand("EXCLUIR");
        JButton btnLimpar = botao("Limpar campos", new Color(235, 239, 245), new Color(45, 57, 76));
        btnLimpar.setActionCommand("LIMPAR");
        JButton btnListar = botao("Recarregar lista", new Color(235, 239, 245), new Color(45, 57, 76));
        btnListar.setActionCommand("LISTAR");
        botoes.add(btnInserir); botoes.add(btnAtualizar); botoes.add(btnExcluir); botoes.add(btnLimpar); botoes.add(btnListar);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 4;
        formulario.add(botoes, c);
        centro.add(formulario, BorderLayout.NORTH);

        JPanel painelTabela = new JPanel(new BorderLayout(0, 8));
        painelTabela.setOpaque(false);
        JLabel tituloTabela = new JLabel("FUNCIONÁRIOS CADASTRADOS");
        tituloTabela.setFont(new Font("SansSerif", Font.BOLD, 12));
        tituloTabela.setForeground(new Color(63, 91, 130));
        painelTabela.add(tituloTabela, BorderLayout.NORTH);
        tabela.setRowHeight(29);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(232, 238, 247));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(222, 228, 237)));
        painelTabela.add(scroll, BorderLayout.CENTER);
        centro.add(painelTabela, BorderLayout.CENTER);

        status.setFont(new Font("SansSerif", Font.PLAIN, 11));
        status.setForeground(new Color(90, 103, 123));
        status.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        raiz.add(status, BorderLayout.SOUTH);

        btnInserir.addActionListener(e -> inserir());
        btnAtualizar.addActionListener(e -> atualizar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparCampos());
        btnListar.addActionListener(e -> carregarFuncionarios());
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints c, String rotulo, JTextField campo, int coluna, int linha) {
        JLabel label = new JLabel(rotulo);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(new Color(65, 76, 94));
        c.gridwidth = 1; c.gridx = coluna; c.gridy = linha;
        painel.add(label, c);
        c.gridy = linha + 1;
        painel.add(campo, c);
    }

    private JButton botao(String texto, Color fundo, Color frente) {
        JButton b = new JButton(texto);
        b.setFocusPainted(false);
        b.setBackground(fundo);
        b.setForeground(frente);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(fundo.equals(Color.WHITE) ? fundo : fundo.darker()),
                BorderFactory.createEmptyBorder(8, 11, 8, 11)));
        return b;
    }

    private void configurarEventos() {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) preencherFormularioDaLinha();
        });
    }

    private Funcionario lerFormulario() {
        String nome = txtNome.getText().trim();
        String cargo = txtCargo.getText().trim();
        String dataTexto = txtData.getText().trim();
        String salarioTexto = txtSalario.getText().trim().replace("R$", "").replace(" ", "").replace(",", ".");
        if (nome.isEmpty() || cargo.isEmpty() || dataTexto.isEmpty() || salarioTexto.isEmpty()) {
            throw new IllegalArgumentException("Preencha todos os campos: nome, cargo, data e salário.");
        }
        if (nome.length() > 100) throw new IllegalArgumentException("O nome deve ter no máximo 100 caracteres.");
        if (cargo.length() > 50) throw new IllegalArgumentException("O cargo deve ter no máximo 50 caracteres.");
        try {
            LocalDate data = LocalDate.parse(dataTexto);
            BigDecimal salario = new BigDecimal(salarioTexto);
            if (salario.signum() < 0) throw new IllegalArgumentException("O salário não pode ser negativo.");
            return new Funcionario(0, nome, cargo, data, salario);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data inválida. Utilize o formato AAAA-MM-DD, por exemplo 2025-03-15.");
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Salário inválido. Exemplo: 3500,00.");
        }
    }

    private void inserir() {
        try {
            Funcionario f = lerFormulario();
            dao.inserir(f);
            JOptionPane.showMessageDialog(this, "Funcionário inserido com sucesso!", "Cadastro", JOptionPane.INFORMATION_MESSAGE);
            limparCampos(); carregarFuncionarios();
            status.setText("Registro inserido com sucesso.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) { mostrarErroBanco(ex); }
    }

    private void atualizar() {
        int id = obterIdSelecionado();
        if (id < 1) return;
        try {
            Funcionario f = lerFormulario();
            f.setId(id);
            dao.atualizar(f);
            JOptionPane.showMessageDialog(this, "Funcionário atualizado com sucesso!", "Atualização", JOptionPane.INFORMATION_MESSAGE);
            limparCampos(); carregarFuncionarios();
            status.setText("Registro " + id + " atualizado com sucesso.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validação", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) { mostrarErroBanco(ex); }
    }

    private void excluir() {
        int id = obterIdSelecionado();
        if (id < 1) return;
        int opcao = JOptionPane.showConfirmDialog(this, "Confirma a exclusão do funcionário ID " + id + "?", "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (opcao != JOptionPane.YES_OPTION) return;
        try {
            dao.excluir(id);
            JOptionPane.showMessageDialog(this, "Funcionário excluído com sucesso!", "Exclusão", JOptionPane.INFORMATION_MESSAGE);
            limparCampos(); carregarFuncionarios();
            status.setText("Registro " + id + " excluído.");
        } catch (SQLException ex) { mostrarErroBanco(ex); }
    }

    private int obterIdSelecionado() {
        if (txtId.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário na tabela primeiro.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return Integer.parseInt(txtId.getText());
    }

    private void carregarFuncionarios() {
        try {
            List<Funcionario> lista = dao.listar();
            preencherTabela(lista);
            status.setText(lista.size() + " funcionário(s) encontrado(s).");
        } catch (SQLException ex) { mostrarErroBanco(ex); }
    }

    private void carregarFuncionariosSilencioso() {
        try { preencherTabela(dao.listar()); }
        catch (SQLException ex) {
            status.setText("Banco indisponível. Confira o MySQL, o banco empresa_rh e o Connector/J.");
        }
    }

    private void preencherTabela(List<Funcionario> lista) {
        modelo.setRowCount(0);
        for (Funcionario f : lista) {
            modelo.addRow(new Object[]{f.getId(), f.getNome(), f.getCargo(), f.getDataContratacao(),
                f.getSalario().setScale(2, java.math.RoundingMode.HALF_UP).toPlainString()});
        }
    }

    private void preencherFormularioDaLinha() {
        int linha = tabela.convertRowIndexToModel(tabela.getSelectedRow());
        txtId.setText(String.valueOf(modelo.getValueAt(linha, 0)));
        txtNome.setText(String.valueOf(modelo.getValueAt(linha, 1)));
        txtCargo.setText(String.valueOf(modelo.getValueAt(linha, 2)));
        txtData.setText(String.valueOf(modelo.getValueAt(linha, 3)));
        txtSalario.setText(String.valueOf(modelo.getValueAt(linha, 4)).replace(".", ","));
    }

    private void limparCampos() {
        txtId.setText(""); txtNome.setText(""); txtCargo.setText(""); txtData.setText(""); txtSalario.setText("");
        tabela.clearSelection(); txtNome.requestFocusInWindow();
    }

    private void mostrarErroBanco(SQLException ex) {
        String mensagem = ex.getMessage() == null ? "Erro desconhecido." : ex.getMessage();
        JOptionPane.showMessageDialog(this, "Não foi possível concluir a operação.\n" + mensagem,
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
        status.setText("Falha na operação: verifique conexão e dados.");
    }
}
