package br.com.cadastroalunos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Janela principal: organiza os cadastros em abas. */
public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        super("CadastroAlunos - Sistema Escolar");
        configurarJanela();

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(new Color(32, 55, 82));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titulo = new JLabel("Sistema de Cadastro Escolar");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        cabecalho.add(titulo, BorderLayout.NORTH);

        JLabel subtitulo = new JLabel("Gerencie alunos, professores e cursos");
        subtitulo.setForeground(new Color(220, 230, 240));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        cabecalho.add(subtitulo, BorderLayout.CENTER);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.BOLD, 14));
        abas.addTab("Alunos", new RegistroPanel(
                "aluno",
                new String[]{"nome", "email"},
                new String[]{"Nome", "E-mail"},
                new String[]{"ID", "Nome", "E-mail"},
                new boolean[]{false, false},
                "Cadastro e listagem de alunos"));
        abas.addTab("Professores", new RegistroPanel(
                "professor",
                new String[]{"nome", "disciplina"},
                new String[]{"Nome", "Disciplina"},
                new String[]{"ID", "Nome", "Disciplina"},
                new boolean[]{false, false},
                "Cadastro e listagem de professores"));
        abas.addTab("Cursos", new RegistroPanel(
                "curso",
                new String[]{"nome", "carga_horaria"},
                new String[]{"Nome", "Carga horaria (horas)"},
                new String[]{"ID", "Nome", "Carga horaria"},
                new boolean[]{false, true},
                "Cadastro e listagem de cursos"));

        add(cabecalho, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        JLabel rodape = new JLabel("Java Swing  |  JDBC  |  MySQL", SwingConstants.RIGHT);
        rodape.setFont(new Font("SansSerif", Font.PLAIN, 11));
        rodape.setForeground(new Color(100, 110, 120));
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 16));
        add(rodape, BorderLayout.SOUTH);
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(780, 540));
        setSize(900, 620);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 250));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    }
}
