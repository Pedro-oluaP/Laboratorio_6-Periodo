package biblioteca.ui;

import biblioteca.dao.BibliotecaRepository;
import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Tela de empréstimos: combos guardam os IDs; a lista mostra as relações Livro/Usuario. */
public class TelaEmprestimos extends JFrame {
    private final BibliotecaRepository dao;
    private final JComboBox<Livro> comboLivro=new JComboBox<>();
    private final JComboBox<Membro> comboMembro=new JComboBox<>();
    private final JTextField dataInicio=EstiloUI.campo();
    private final JTextField dataPrevista=EstiloUI.campo();
    private final JComboBox<String> filtro=new JComboBox<>(new String[]{"Todos","Ativos","Finalizados"});
    private final DefaultTableModel modelo=new DefaultTableModel(new Object[]{"ID","Livro","Responsável","Empréstimo","Prevista","Devolução","Situação"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable tabela=new JTable(modelo);
    private final JLabel status=new JLabel("A disponibilidade do acervo é atualizada a cada retirada e devolução.");
    private Integer emprestimoSelecionado=null;
    private boolean selecionadoAtivo=false;

    public TelaEmprestimos(BibliotecaRepository dao){
        this.dao=dao;EstiloUI.preparar(this,"Gerenciamento de Empréstimos",1120,730);
        JPanel base=new JPanel(new BorderLayout(0,13));base.setBackground(EstiloUI.FUNDO);base.setBorder(new EmptyBorder(24,28,20,28));
        base.add(EstiloUI.cabecalho("Gerenciamento de Empréstimos","Registre a retirada e finalize a devolução dos livros."),BorderLayout.NORTH);
        JPanel centro=new JPanel(new BorderLayout(0,13));centro.setOpaque(false);
        JPanel formulario=EstiloUI.cartao();formulario.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(224,230,238)),"Novo empréstimo"),new EmptyBorder(12,12,12,12)));
        JPanel campos=new JPanel(new GridLayout(2,2,12,8));campos.setOpaque(false);
        campos.add(labelCombo("Livro disponível",comboLivro));campos.add(labelCombo("Membro",comboMembro));campos.add(labelField("Data do empréstimo (AAAA-MM-DD)",dataInicio));campos.add(labelField("Previsão de devolução (AAAA-MM-DD)",dataPrevista));
        formulario.add(campos,BorderLayout.CENTER);
        JPanel acoes=new JPanel(new FlowLayout(FlowLayout.LEFT,8,3));acoes.setOpaque(false);
        JButton realizar=EstiloUI.botao("Realizar Empréstimo",true),encerrar=EstiloUI.botao("Encerrar selecionado",false),atualizar=EstiloUI.botao("Listar / Atualizar",false);
        acoes.add(realizar);acoes.add(encerrar);acoes.add(atualizar);acoes.add(new JLabel("  Exibir: "));acoes.add(filtro);formulario.add(acoes,BorderLayout.SOUTH);centro.add(formulario,BorderLayout.NORTH);
        EstiloUI.configurarTabela(tabela);tabela.getColumnModel().getColumn(0).setMaxWidth(55);tabela.getColumnModel().getColumn(6).setMinWidth(110);tabela.getColumnModel().getColumn(6).setPreferredWidth(120);tabela.getColumnModel().getColumn(6).setMaxWidth(130);
        JScrollPane scroll=new JScrollPane(tabela);scroll.setBorder(BorderFactory.createLineBorder(new Color(224,230,238)));
        JPanel listagem=EstiloUI.cartao();listagem.add(new JLabel("Histórico de empréstimos (títulos e nomes obtidos por JOIN)"),BorderLayout.NORTH);listagem.add(scroll,BorderLayout.CENTER);centro.add(listagem,BorderLayout.CENTER);
        base.add(centro,BorderLayout.CENTER);status.setForeground(EstiloUI.CINZA);status.setBorder(new EmptyBorder(2,3,0,3));base.add(status,BorderLayout.SOUTH);setContentPane(base);
        dataInicio.setText(LocalDate.now().toString());dataPrevista.setText(LocalDate.now().plusDays(14).toString());
        realizar.addActionListener(e->executar(()->{Livro l=(Livro)comboLivro.getSelectedItem();Membro m=(Membro)comboMembro.getSelectedItem();if(l==null||m==null)throw new IllegalArgumentException("Cadastre/seleciona um livro disponível e um membro.");LocalDate data=parseData(dataInicio.getText());LocalDate previsao=parseData(dataPrevista.getText());dao.realizarEmprestimo(l.getId(),m.getId(),data,previsao);dataInicio.setText(LocalDate.now().toString());dataPrevista.setText(LocalDate.now().plusDays(14).toString());carregarCombos();carregarTabela();mensagem("Empréstimo registrado com sucesso.");}));
        encerrar.addActionListener(e->executar(()->{if(emprestimoSelecionado==null||!selecionadoAtivo)throw new IllegalArgumentException("Selecione um empréstimo ATIVO na tabela.");if(JOptionPane.showConfirmDialog(this,"Confirmar encerramento do empréstimo?","Confirmar devolução",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;dao.encerrarEmprestimo(emprestimoSelecionado,LocalDate.now());carregarCombos();carregarTabela();mensagem("Empréstimo finalizado.");}));
        atualizar.addActionListener(e->{carregarCombos();carregarTabela();});filtro.addActionListener(e->carregarTabela());
        tabela.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())preencherSelecao();});
        carregarCombos();carregarTabela();
    }
    private JPanel labelCombo(String t,JComboBox<?> c){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);p.add(EstiloUI.rotulo(t),BorderLayout.NORTH);p.add(c,BorderLayout.CENTER);return p;}
    private JPanel labelField(String t,JTextField f){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);p.add(EstiloUI.rotulo(t),BorderLayout.NORTH);p.add(f,BorderLayout.CENTER);return p;}
    private LocalDate parseData(String s){try{return LocalDate.parse(s.trim());}catch(DateTimeParseException ex){throw new IllegalArgumentException("Data inválida. Use o formato AAAA-MM-DD.");}}
    private void carregarCombos(){try{Object livroAtual=comboLivro.getSelectedItem(),membroAtual=comboMembro.getSelectedItem();comboLivro.removeAllItems();List<Livro> livros=dao.listarLivrosDisponiveis();for(Livro l:livros)comboLivro.addItem(l);comboMembro.removeAllItems();for(Membro m:dao.listarMembros())comboMembro.addItem(m);if(livroAtual instanceof Livro l){for(int i=0;i<comboLivro.getItemCount();i++)if(comboLivro.getItemAt(i).getId().equals(l.getId()))comboLivro.setSelectedIndex(i);}if(membroAtual instanceof Membro m){for(int i=0;i<comboMembro.getItemCount();i++)if(comboMembro.getItemAt(i).getId()==m.getId())comboMembro.setSelectedIndex(i);}}catch(Exception ex){erro(ex);}}
    private void carregarTabela(){try{modelo.setRowCount(0);String f=(String)filtro.getSelectedItem();for(Emprestimo e:dao.listarEmprestimos(f))modelo.addRow(new Object[]{e.getId(),e.getTituloLivro(),e.getNomeMembro(),e.getDataInicio(),e.getDataPrevistaTexto(),e.getDataFim()==null?"—":e.getDataFim(),e.getSituacao()});mensagem(modelo.getRowCount()+" empréstimo(s) listado(s).");}catch(Exception ex){erro(ex);}}
    private void preencherSelecao(){int r=tabela.getSelectedRow();if(r<0){emprestimoSelecionado=null;selecionadoAtivo=false;return;}r=tabela.convertRowIndexToModel(r);emprestimoSelecionado=(Integer)modelo.getValueAt(r,0);selecionadoAtivo="ATIVO".equals(modelo.getValueAt(r,6));mensagem("Empréstimo "+emprestimoSelecionado+" selecionado — "+(selecionadoAtivo?"ativo":"finalizado")+".");}
    private void executar(Acao a){try{a.executar();}catch(Exception ex){erro(ex);}}
    private void erro(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Atenção",JOptionPane.WARNING_MESSAGE);mensagem("Operação não concluída.");}
    private void mensagem(String s){status.setText(s);}
    @FunctionalInterface private interface Acao{void executar()throws Exception;}
}
