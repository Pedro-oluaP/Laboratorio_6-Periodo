import java.time.LocalDate;
import java.util.List;

/**
 * Atividade Prática Avaliativa 01 - Sistema de gerenciamento de biblioteca.
 * Classe principal: demonstra o funcionamento do sistema.
 */
public class SistemaBiblioteca {

    public static void main(String[] args) {

        Biblioteca biblioteca = new Biblioteca("Biblioteca Central");
        LocalDate hoje = LocalDate.now();

        System.out.println("===== " + biblioteca.getNome().toUpperCase() + " =====\n");

        // ----- Cadastro de livros -----
        System.out.println(">> Cadastrando livros...");
        try {
            biblioteca.cadastrarLivro(new Livro("111", "Dom Casmurro", "Machado de Assis", 1899));
            biblioteca.cadastrarLivro(new Livro("222", "O Cortiço", "Aluísio Azevedo", 1890));
            biblioteca.cadastrarLivro(new Livro("333", "Java: Como Programar", "Paul Deitel", 2017));
            biblioteca.cadastrarLivro(new Livro("444", "Clean Code", "Robert C. Martin", 2008));
            biblioteca.cadastrarLivro(new Livro("555", "Vidas Secas", "Graciliano Ramos", 1938));
            // ISBN repetido para testar a validação
            biblioteca.cadastrarLivro(new Livro("111", "Livro Duplicado", "Fulano", 2000));
        } catch (BibliotecaException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        // ----- Cadastro de membros -----
        System.out.println("\n>> Cadastrando membros...");
        try {
            biblioteca.cadastrarMembro(new Estudante(1, "Ana Souza", "ana@email.com", "Engenharia de Software"));
            biblioteca.cadastrarMembro(new Estudante(2, "Bruno Lima", "bruno@email.com", "Sistemas de Informação"));
            biblioteca.cadastrarMembro(new Professor(3, "Carla Mendes", "carla@email.com", "Computação"));
        } catch (BibliotecaException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        imprimirMembros(biblioteca.getMembros());
        imprimirLivros("\n--- Acervo completo ---", biblioteca.getLivros());

        // ----- Empréstimos -----
        System.out.println("\n>> Realizando empréstimos...");
        tentarEmprestar(biblioteca, "111", 1, hoje);
        tentarEmprestar(biblioteca, "222", 1, hoje);
        tentarEmprestar(biblioteca, "333", 1, hoje);
        // Ana já tem 3 livros (limite de estudante) -> deve falhar
        tentarEmprestar(biblioteca, "444", 1, hoje);
        // Livro já emprestado -> deve falhar
        tentarEmprestar(biblioteca, "111", 2, hoje);
        tentarEmprestar(biblioteca, "444", 3, hoje);
        // Livro inexistente -> deve falhar
        tentarEmprestar(biblioteca, "999", 2, hoje);

        System.out.println("\n--- Empréstimos ativos ---");
        for (Emprestimo e : biblioteca.listarEmprestimosAtivos()) {
            System.out.println(e);
        }

        imprimirLivros("\n--- Livros disponíveis ---", biblioteca.listarDisponiveis());

        // ----- Busca -----
        imprimirLivros("\n--- Busca por \"java\" ---", biblioteca.buscarPorTitulo("java"));

        // ----- Devoluções -----
        System.out.println("\n>> Devolvendo livros...");
        tentarDevolver(biblioteca, "111", hoje.plusDays(5));   // no prazo
        tentarDevolver(biblioteca, "222", hoje.plusDays(12));  // 5 dias de atraso
        tentarDevolver(biblioteca, "555", hoje.plusDays(1));   // sem empréstimo -> erro

        // ----- Remoções -----
        System.out.println("\n>> Testando remoções...");
        try {
            biblioteca.removerLivro("444");
        } catch (BibliotecaException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        try {
            biblioteca.removerLivro("555");
            System.out.println("Livro 555 removido com sucesso.");
        } catch (BibliotecaException e) {
            System.out.println("Erro: " + e.getMessage());
        }

        // ----- Situação final -----
        System.out.println("\n--- Histórico de empréstimos ---");
        for (Emprestimo e : biblioteca.getHistorico()) {
            System.out.println(e);
        }

        imprimirMembros(biblioteca.getMembros());
        imprimirLivros("\n--- Acervo final ---", biblioteca.getLivros());
    }

    private static void tentarEmprestar(Biblioteca b, String isbn, int idMembro, LocalDate data) {
        try {
            Emprestimo e = b.emprestarLivro(isbn, idMembro, data);
            System.out.println("OK: " + e.getMembro().getNome() + " pegou \""
                    + e.getLivro().getTitulo() + "\".");
        } catch (BibliotecaException ex) {
            System.out.println("Erro: " + ex.getMessage());
        }
    }

    private static void tentarDevolver(Biblioteca b, String isbn, LocalDate data) {
        try {
            double multa = b.devolverLivro(isbn, data);
            if (multa > 0) {
                System.out.printf("Livro %s devolvido com atraso. Multa: R$ %.2f%n", isbn, multa);
            } else {
                System.out.println("Livro " + isbn + " devolvido no prazo.");
            }
        } catch (BibliotecaException ex) {
            System.out.println("Erro: " + ex.getMessage());
        }
    }

    private static void imprimirLivros(String titulo, List<Livro> livros) {
        System.out.println(titulo);
        if (livros.isEmpty()) {
            System.out.println("(nenhum livro)");
        }
        for (Livro l : livros) {
            System.out.println(l);
        }
    }

    private static void imprimirMembros(List<Membro> membros) {
        System.out.println("\n--- Membros ---");
        for (Membro m : membros) {
            System.out.println(m);
        }
    }
}
