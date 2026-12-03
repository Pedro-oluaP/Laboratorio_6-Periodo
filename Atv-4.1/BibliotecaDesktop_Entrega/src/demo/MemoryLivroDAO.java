package demo;

import dao.LivroDAO;
import model.Livro;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** DAO em memoria usado exclusivamente para demonstrar as telas sem MySQL. */
public class MemoryLivroDAO extends LivroDAO {
    private final List<Livro> livros = new ArrayList<>();
    private final AtomicInteger sequence = new AtomicInteger(6);

    public MemoryLivroDAO() {
        livros.add(new Livro(1, "O Pequeno Principe", "Antoine de Saint-Exupery", "Agir", 1943, "9788522005230", 7));
        livros.add(new Livro(2, "Dom Casmurro", "Machado de Assis", "Principis", 1899, "9786555520011", 4));
        livros.add(new Livro(3, "Capitaes da Areia", "Jorge Amado", "Companhia das Letras", 1937, "9788535914061", 3));
        livros.add(new Livro(4, "A Hora da Estrela", "Clarice Lispector", "Rocco", 1977, "9788532508126", 5));
        livros.add(new Livro(5, "Quarto de Despejo", "Carolina Maria de Jesus", "Atica", 1960, "9788508171279", 2));
    }

    @Override public synchronized boolean inserir(Livro livro) {
        for (Livro existente : livros) if (existente.getIsbn().equalsIgnoreCase(livro.getIsbn())) return false;
        Livro novo = copiar(livro); novo.setId(sequence.getAndIncrement()); livros.add(novo); return true;
    }
    @Override public synchronized List<Livro> listarTodos() { return livros.stream().map(this::copiar).collect(Collectors.toList()); }
    @Override public synchronized Optional<Livro> buscarPorId(int id) { return livros.stream().filter(l -> l.getId() == id).findFirst().map(this::copiar); }
    @Override public synchronized List<Livro> pesquisar(String termo) {
        String t = termo.toLowerCase();
        return livros.stream().filter(l -> l.getTitulo().toLowerCase().contains(t) || l.getAutor().toLowerCase().contains(t)).map(this::copiar).collect(Collectors.toList());
    }
    @Override public synchronized boolean atualizar(Livro livro) {
        for (int i = 0; i < livros.size(); i++) if (livros.get(i).getId() == livro.getId()) { livros.set(i, copiar(livro)); return true; }
        return false;
    }
    @Override public synchronized boolean excluir(int id) { return livros.removeIf(l -> l.getId() == id); }

    private Livro copiar(Livro l) {
        return new Livro(l.getId(), l.getTitulo(), l.getAutor(), l.getEditora(), l.getAnoPublicacao(), l.getIsbn(), l.getQuantidade());
    }
}
