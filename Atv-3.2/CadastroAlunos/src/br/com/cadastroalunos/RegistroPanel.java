package br.com.cadastroalunos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
 * Painel reutilizavel para cadastrar e listar cada entidade do banco.
 * Os nomes de tabelas e colunas sao definidos internamente pela aplicacao.
 */
public class RegistroPanel extends JPanel {

    private final String tabela;
    private final String[] colunasBanco;
    private final String[] rotulosCampos;
    private final boolean[] camposNumericos;
    private final JTextField[] campos;
    private final DefaultTableModel modelo;
    private final JTable tabelaDados;
    private final JLabel mensagemStatus;

    public RegistroPanel(String tabela, String[] colunasBanco,
            String[] rotulosCampos, String[] titulosTabela,
            boolean[] camposNumericos, String descricao) {
        this.tabela = tabela;
        this.colunasBanco = colunasBanco.clone();
        this.rotulosCampos = rotulosCampos.clone();
        this.camposNumericos = camposNumericos.clone();
        this.campos = new JTextField[rotulosCampos.length];

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        setBackground(new Color(245, 247, 250));

        JLabel titulo = new JLabel(descricao);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        titulo.setForeground(new Color(35, 52, 72));
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JPanel formulario = criarFormulario();
        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(titulo, BorderLayout.NORTH);
        topo.add(formulario, BorderLayout.CENTER);

        modelo = new DefaultTableModel(titulosTabela, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaDados = new JTable(modelo);
        tabelaDados.setRowHeight(26);
        tabelaDados.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelaDados.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabelaDados.setFillsViewportHeight(true);
        tabelaDados.setAutoCreateRowSorter(true);

        JScrollPane rolagem = new JScrollPane(tabelaDados);
        rolagem.setBorder(BorderFactory.createTitledBorder("Registros cadastrados"));

        mensagemStatus = new JLabel("Preencha os campos e selecione Inserir ou Listar.");
        mensagemStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        mensagemStatus.setForeground(new Color(80, 95, 110));

        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(mensagemStatus, BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setOpaque(true);
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 233)),
                BorderFactory.createEmptyBorder(13, 14, 13, 14)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < rotulosCampos.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            JLabel rotulo = new JLabel(rotulosCampos[i] + ":");
            rotulo.setFont(new Font("SansSerif", Font.BOLD, 12));
            painel.add(rotulo, c);

            c.gridx = 1;
            c.weightx = 1;
            campos[i] = new JTextField(24);
            campos[i].setFont(new Font("SansSerif", Font.PLAIN, 13));
            campos[i].setToolTipText("Informe " + rotulosCampos[i].toLowerCase());
            painel.add(campos[i], c);
        }

        JPanel botoes = new JPanel();
        botoes.setOpaque(false);
        JButton inserir = new JButton("Inserir");
        JButton listar = new JButton("Listar");
        estilizarBotao(inserir, new Color(30, 112, 82));
        estilizarBotao(listar, new Color(43, 91, 145));
        inserir.addActionListener(evento -> inserirRegistro());
        listar.addActionListener(evento -> listarRegistros());
        botoes.add(inserir);
        botoes.add(listar);

        c.gridx = 0;
        c.gridy = rotulosCampos.length;
        c.gridwidth = 2;
        c.weightx = 1;
        painel.add(botoes, c);
        return painel;
    }

    private void estilizarBotao(JButton botao, Color cor) {
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setFont(new Font("SansSerif", Font.BOLD, 12));
        botao.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        botao.setOpaque(true);
    }

    private void inserirRegistro() {
        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            valores[i] = campos[i].getText().trim();
            if (valores[i].isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Preencha o campo " + rotulosCampos[i] + ".",
                        "Campo obrigatorio", JOptionPane.WARNING_MESSAGE);
                campos[i].requestFocusInWindow();
                return;
            }
            if (camposNumericos[i]) {
                try {
                    int numero = Integer.parseInt(valores[i]);
                    if (numero <= 0) {
                        throw new NumberFormatException("O valor deve ser positivo.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "O campo " + rotulosCampos[i] + " deve conter um numero inteiro positivo.",
                            "Valor invalido", JOptionPane.WARNING_MESSAGE);
                    campos[i].requestFocusInWindow();
                    return;
                }
            }
        }

        if (tabela.equals("aluno") && !valores[1].matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Informe um e-mail valido.", "E-mail invalido", JOptionPane.WARNING_MESSAGE);
            campos[1].requestFocusInWindow();
            return;
        }

        String sql = "INSERT INTO " + tabela + " (" + String.join(", ", colunasBanco)
                + ") VALUES (" + String.join(", ", criarMarcadores()) + ")";

        try (Connection conexao = ConnectionFactory.getConnection();
                PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                if (camposNumericos[i]) {
                    comando.setInt(i + 1, Integer.parseInt(valores[i]));
                } else {
                    comando.setString(i + 1, valores[i]);
                }
            }

            comando.executeUpdate();
            limparCampos();
            mensagemStatus.setText("Registro inserido com sucesso.");
            JOptionPane.showMessageDialog(this,
                    "Registro cadastrado com sucesso!", "Cadastro concluido",
                    JOptionPane.INFORMATION_MESSAGE);
            listarRegistros();
        } catch (SQLException ex) {
            exibirErro("Nao foi possivel inserir o registro.", ex);
        }
    }

    private String[] criarMarcadores() {
        String[] marcadores = new String[colunasBanco.length];
        for (int i = 0; i < marcadores.length; i++) {
            marcadores[i] = "?";
        }
        return marcadores;
    }

    private void listarRegistros() {
        modelo.setRowCount(0);
        String sql = "SELECT id, " + String.join(", ", colunasBanco)
                + " FROM " + tabela + " ORDER BY id";

        try (Connection conexao = ConnectionFactory.getConnection();
                PreparedStatement comando = conexao.prepareStatement(sql);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                Object[] linha = new Object[colunasBanco.length + 1];
                linha[0] = resultado.getInt("id");
                for (int i = 0; i < colunasBanco.length; i++) {
                    linha[i + 1] = resultado.getObject(colunasBanco[i]);
                }
                modelo.addRow(linha);
            }
            mensagemStatus.setText(modelo.getRowCount() + " registro(s) encontrado(s).");
        } catch (SQLException ex) {
            exibirErro("Nao foi possivel listar os registros.", ex);
        }
    }

    private void limparCampos() {
        for (JTextField campo : campos) {
            campo.setText("");
        }
        if (campos.length > 0) {
            campos[0].requestFocusInWindow();
        }
    }

    private void exibirErro(String contexto, SQLException ex) {
        mensagemStatus.setText("Falha na operacao. Verifique a conexao com o banco de dados.");
        JOptionPane.showMessageDialog(this,
                contexto + "\n\nDetalhes: " + ex.getMessage(),
                "Erro de banco de dados", JOptionPane.ERROR_MESSAGE);
    }
}
