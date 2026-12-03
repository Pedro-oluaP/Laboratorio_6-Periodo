package biblioteca.ui;

import biblioteca.dao.BibliotecaDAO;
import biblioteca.model.Membro;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** CRUD de membros; a tabela guarda o ID que identifica o registro no DAO. */
public class TelaMembros extends JFrame {
    private final BibliotecaDAO dao;
    private final JTextField nome=EstiloUI.campo(), matricula=EstiloUI.campo(), contato=EstiloUI.campo();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "Matrícula", "Contato"},0) {
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable tabela=new JTable(modelo);
    private final JLabel status=new JLabel("Selecione um membro na tabela para editar ou remover.");
    private Integer idSelecionado=null;

    public TelaMembros(BibliotecaDAO dao) {
        this.dao=dao; EstiloUI.preparar(this,"Gerenciamento de Membros",1000,680);
        JPanel base=new JPanel(new BorderLayout(0,13)); base.setBackground(EstiloUI.FUNDO); base.setBorder(new EmptyBorder(24,28,20,28));
        base.add(EstiloUI.cabecalho("Gerenciamento de Membros","Gerencie os cadastros de pessoas autorizadas a retirar livros."),BorderLayout.NORTH);
        JPanel centro=new JPanel(new BorderLayout(0,13)); centro.setOpaque(false);
        JPanel formulario=EstiloUI.cartao(); formulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(224,230,238)),"Dados do membro"),new EmptyBorder(12,12,12,12)));
        JPanel campos=new JPanel(new GridLayout(1,3,12,8)); campos.setOpaque(false);
        campos.add(labelField("Nome *",nome)); campos.add(labelField("Matrícula *",matricula)); campos.add(labelField("Contato",contato)); formulario.add(campos,BorderLayout.CENTER);
        JPanel acoes=new JPanel(new FlowLayout(FlowLayout.LEFT,8,3)); acoes.setOpaque(false);
        JButton inserir=EstiloUI.botao("Cadastrar",true), editar=EstiloUI.botao("Editar selecionado",false), remover=EstiloUI.botao("Remover selecionado",false), listar=EstiloUI.botao("Listar / Atualizar",false), limpar=EstiloUI.botao("Limpar",false);
        acoes.add(inserir); acoes.add(editar); acoes.add(remover); acoes.add(listar); acoes.add(limpar); formulario.add(acoes,BorderLayout.SOUTH);
        centro.add(formulario,BorderLayout.NORTH); EstiloUI.configurarTabela(tabela); tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        JScrollPane scroll=new JScrollPane(tabela); scroll.setBorder(BorderFactory.createLineBorder(new Color(224,230,238)));
        JPanel listagem=EstiloUI.cartao(); listagem.add(new JLabel("Membros cadastrados"),BorderLayout.NORTH); listagem.add(scroll,BorderLayout.CENTER); centro.add(listagem,BorderLayout.CENTER);
        base.add(centro,BorderLayout.CENTER); status.setForeground(EstiloUI.CINZA); status.setBorder(new EmptyBorder(2,3,0,3)); base.add(status,BorderLayout.SOUTH); setContentPane(base);
        inserir.addActionListener(e->executar(()->{validar();dao.inserirMembro(nome.getText().trim(),matricula.getText().trim(),contato.getText().trim());limpar();carregar();mensagem("Membro cadastrado com sucesso.");}));
        editar.addActionListener(e->executar(()->{exigirSelecao();validar();dao.atualizarMembro(idSelecionado,nome.getText().trim(),matricula.getText().trim(),contato.getText().trim());limpar();carregar();mensagem("Membro atualizado com sucesso.");}));
        remover.addActionListener(e->executar(()->{exigirSelecao();if(JOptionPane.showConfirmDialog(this,"Remover o membro selecionado?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){dao.excluirMembro(idSelecionado);limpar();carregar();mensagem("Membro removido.");}}));
        listar.addActionListener(e->carregar()); limpar.addActionListener(e->limpar());
        tabela.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())preencherSelecao();}); carregar();
    }
    private JPanel labelField(String t,JTextField f){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);p.add(EstiloUI.rotulo(t),BorderLayout.NORTH);p.add(f,BorderLayout.CENTER);return p;}
    private void validar(){if(nome.getText().isBlank()||matricula.getText().isBlank())throw new IllegalArgumentException("Nome e matrícula são obrigatórios.");if(nome.getText().trim().length()>200||matricula.getText().trim().length()>50||contato.getText().trim().length()>100)throw new IllegalArgumentException("Limite excedido: nome 200, matrícula 50, contato 100 caracteres.");}
    private void exigirSelecao(){if(idSelecionado==null)throw new IllegalArgumentException("Selecione um membro na tabela.");}
    private void preencherSelecao(){int r=tabela.getSelectedRow();if(r<0)return;r=tabela.convertRowIndexToModel(r);idSelecionado=(Integer)modelo.getValueAt(r,0);nome.setText(txt(modelo.getValueAt(r,1)));matricula.setText(txt(modelo.getValueAt(r,2)));contato.setText(txt(modelo.getValueAt(r,3)));mensagem("Membro "+idSelecionado+" selecionado.");}
    private String txt(Object o){return o==null?"":o.toString();}
    private void carregar(){try{modelo.setRowCount(0);for(Membro m:dao.listarMembros())modelo.addRow(new Object[]{m.getId(),m.getNome(),m.getMatricula(),m.getContato()});mensagem(modelo.getRowCount()+" membro(s) listado(s).");}catch(SQLException ex){erro(ex);}}
    private void limpar(){idSelecionado=null;tabela.clearSelection();nome.setText("");matricula.setText("");contato.setText("");}
    private void executar(Acao a){try{a.executar();}catch(Exception ex){erro(ex);}}
    private void erro(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Atenção",JOptionPane.WARNING_MESSAGE);mensagem("Operação não concluída.");}
    private void mensagem(String s){status.setText(s);}
    @FunctionalInterface private interface Acao{void executar()throws Exception;}
}
