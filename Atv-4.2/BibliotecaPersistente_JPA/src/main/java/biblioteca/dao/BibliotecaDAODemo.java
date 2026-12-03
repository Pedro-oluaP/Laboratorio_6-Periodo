package biblioteca.dao;

import biblioteca.model.Emprestimo;
import biblioteca.model.Livro;
import biblioteca.model.Membro;
import biblioteca.model.Usuario;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Repositório em memória apenas para demonstração da interface, nunca é persistência real. */
public class BibliotecaDAODemo implements BibliotecaRepository {
    private final List<Livro> livros = new ArrayList<>();
    private final List<Membro> membros = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final AtomicInteger livroIds = new AtomicInteger(1), membroIds = new AtomicInteger(1), emprestimoIds = new AtomicInteger(1);

    public BibliotecaDAODemo() {
        inserirLivro("Dom Casmurro", "Machado de Assis", 1899, "978-85-359-0277-5", 3);
        inserirLivro("O Cortiço", "Aluísio Azevedo", 1890, "978-85-260-1114-2", 2);
        inserirMembro("Ana Souza", "MAT-001", "ana@email.com");
        inserirMembro("Carlos Lima", "MAT-002", "carlos@email.com");
    }
    @Override public boolean isDemo() { return true; }
    @Override public String getTecnologia() { return "MODO DEMONSTRAÇÃO: dados em memória, sem gravação no MySQL"; }
    @Override public List<Livro> listarLivros() { return new ArrayList<>(livros); }
    @Override public List<Livro> listarLivrosDisponiveis() { return livros.stream().filter(l -> l.getQuantidadeDisponivel() > 0).toList(); }
    @Override public void inserirLivro(String t,String a,Integer ano,String isbn,int total) { livros.add(new Livro(livroIds.getAndIncrement(),t,a,ano,isbn,total,total)); }
    @Override public void atualizarLivro(int id,String t,String a,Integer ano,String isbn,int total) {
        Livro l = livro(id); l.setTitulo(t); l.setAutor(a); l.setAno(ano); l.setIsbn(isbn); l.atualizarQuantidadeTotal(total);
    }
    @Override public void excluirLivro(int id) { if (emprestimos.stream().anyMatch(e -> e.getLivroId()==id)) throw new IllegalStateException("Livro possui histórico de empréstimos."); livros.removeIf(l -> l.getId()==id); }
    @Override public List<Membro> listarMembros() { return new ArrayList<>(membros); }
    @Override public void inserirMembro(String n,String m,String c) {
        if (membros.stream().anyMatch(x -> x.getMatricula().equalsIgnoreCase(m))) throw new IllegalArgumentException("Matrícula já cadastrada.");
        membros.add(new Membro(membroIds.getAndIncrement(),n,m,c));
    }
    @Override public void atualizarMembro(int id,String n,String mat,String c) {
        Membro m = membro(id); if (membros.stream().anyMatch(x -> x.getId()!=id && x.getMatricula().equalsIgnoreCase(mat))) throw new IllegalArgumentException("Matrícula já cadastrada.");
        m.setNome(n); m.setMatricula(mat); m.setContato(c);
    }
    @Override public void excluirMembro(int id) { if (emprestimos.stream().anyMatch(e -> e.getMembroId()==id)) throw new IllegalStateException("Membro possui histórico de empréstimos."); membros.removeIf(m -> m.getId()==id); }
    @Override public List<Emprestimo> listarEmprestimos(String filtro) {
        return emprestimos.stream().filter(e -> "Todos".equals(filtro) || ("Ativos".equals(filtro) && e.isAtivo()) || ("Finalizados".equals(filtro) && !e.isAtivo())).toList();
    }
    @Override public void realizarEmprestimo(int livroId,int membroId,LocalDate inicio,LocalDate prevista) {
        Livro l=livro(livroId); Membro m=membro(membroId); l.registrarRetirada();
        Usuario u=new Usuario(m.getNome(),m.getMatricula(),m.getContato()); u.setId(m.getId());
        emprestimos.add(new EmprestimoDemo(emprestimoIds.getAndIncrement(),l,u,inicio,prevista).asEmprestimo());
    }
    @Override public void encerrarEmprestimo(int id,LocalDate fim) {
        Emprestimo e=emprestimos.stream().filter(x -> x.getId()==id).findFirst().orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));
        if (!e.isAtivo()) throw new IllegalStateException("Empréstimo já finalizado.");
        e.finalizar(fim); livro(e.getLivroId()).registrarDevolucao();
    }
    private Livro livro(int id) { return livros.stream().filter(l -> l.getId()==id).findFirst().orElseThrow(() -> new IllegalArgumentException("Livro não encontrado.")); }
    private Membro membro(int id) { return membros.stream().filter(m -> m.getId()==id).findFirst().orElseThrow(() -> new IllegalArgumentException("Membro não encontrado.")); }

    /* Projeção local simples evita depender do EntityManager no modo de demonstração. */
    private static class EmprestimoDemo {
        private final int id; private final Livro livro; private final Usuario usuario; private final LocalDate inicio, prevista;
        EmprestimoDemo(int id,Livro l,Usuario u,LocalDate i,LocalDate p){this.id=id;livro=l;usuario=u;inicio=i;prevista=p;}
        Emprestimo asEmprestimo(){return new Emprestimo(id,livro.getId(),usuario.getId(),livro.getTitulo(),usuario.getNome(),inicio.toString(),prevista.toString(),null,"ATIVO");}
    }
}
