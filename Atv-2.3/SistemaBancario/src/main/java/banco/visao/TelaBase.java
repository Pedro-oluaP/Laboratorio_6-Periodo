package banco.visao;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.table.DefaultTableModel;

/**
 * Classe-base das telas secundárias. Reúne o que é comum a todas:
 * guardar o menu principal, voltar a ele (botão "Voltar" ou X da janela)
 * e criar tabelas não editáveis.
 *
 * Aluno: NOME DO ALUNO
 */
public abstract class TelaBase extends JFrame {

    private final TelaPrincipal menu;

    protected TelaBase(String titulo, TelaPrincipal menu) {
        super(titulo);
        this.menu = menu;
        setDefaultCloseOperation(HIDE_ON_CLOSE); // o X só esconde a janela
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                voltar(); // ... e o menu principal reaparece
            }
        });
    }

    /** Recarrega tabelas e combos com os dados atuais do Banco. */
    public abstract void atualizar();

    protected void voltar() {
        setVisible(false);
        menu.setVisible(true);
    }

    protected DefaultTableModel criarModeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }
}
