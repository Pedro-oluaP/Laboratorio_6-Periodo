package biblioteca.visao;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.table.DefaultTableModel;

/**
 * Classe-base das telas secundárias (Livros, Membros e Empréstimos).
 *
 * Concentra o que é comum a todas, evitando repetir código:
 *  - guardar a referência ao menu principal;
 *  - voltar ao menu (pelo botão "Voltar" ou pelo X da janela);
 *  - criar tabelas não editáveis.
 */
public abstract class TelaBase extends JFrame {

    private final TelaPrincipal menu;

    protected TelaBase(String titulo, TelaPrincipal menu) {
        super(titulo);
        this.menu = menu;

        // Ao clicar no X, a janela só se esconde (não encerra o programa)...
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        // ...e o menu principal volta a aparecer
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                voltar();
            }
        });
    }

    /** Recarrega os dados exibidos (tabelas e combos) a partir da Biblioteca. */
    public abstract void atualizar();

    /** Esconde esta tela e mostra o menu principal. */
    protected void voltar() {
        setVisible(false);
        menu.setVisible(true);
    }

    /** Cria um modelo de tabela em que as células não podem ser editadas. */
    protected DefaultTableModel criarModeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }
}
