package controller;

import dao.LivroDAO;
import model.Livro;
import view.LivroView;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import java.util.Optional;

/** Valida as entradas da View e solicita operacoes ao LivroDAO. */
public class LivroController {
    private final LivroView view;
    private final LivroDAO livroDAO;

    public LivroController(LivroView view, LivroDAO livroDAO) {
        this.view = view;
        this.livroDAO = livroDAO;
        configurarAcoes();
    }

    public LivroView getView() { return view; }

    public void carregarLivros() {
        try { view.exibirLivros(livroDAO.listarTodos()); }
        catch (SQLException ex) { view.mostrarFalha("Erro ao listar livros: " + ex.getMessage()); }
    }

    private void configurarAcoes() {
        view.setAcoes(new LivroView.Acoes() {
            @Override public void cadastrar(Livro livro) { cadastrarLivro(livro); }
            @Override public void atualizar(Livro livro) { atualizarLivro(livro); }
            @Override public void excluir(int id) { excluirLivro(id); }
            @Override public void listar() { carregarLivros(); }
            @Override public void pesquisar(String termo) { pesquisarLivros(termo); }
            @Override public void consultarId(int id) { consultarLivro(id); }
        });
    }

    private void cadastrarLivro(Livro livro) {
        if (!validar(livro)) return;
        try {
            if (livroDAO.inserir(livro)) {
                view.mostrarMensagem("Livro cadastrado com sucesso.");
                view.limparFormulario();
                carregarLivros();
            }
        } catch (SQLException ex) { view.mostrarFalha("Nao foi possivel cadastrar. Verifique se o ISBN ja existe.\n" + ex.getMessage()); }
    }

    private void atualizarLivro(Livro livro) {
        if (livro.getId() <= 0) { view.mostrarErro("Selecione um livro na tabela antes de atualizar."); return; }
        if (!validar(livro)) return;
        try {
            if (livroDAO.atualizar(livro)) {
                view.mostrarMensagem("Livro atualizado com sucesso.");
                view.limparFormulario();
                carregarLivros();
            } else view.mostrarErro("Nenhum livro foi atualizado. Confira o ID.");
        } catch (SQLException ex) { view.mostrarFalha("Erro ao atualizar livro: " + ex.getMessage()); }
    }

    private void excluirLivro(int id) {
        try {
            if (livroDAO.excluir(id)) {
                view.mostrarMensagem("Livro excluido com sucesso.");
                view.limparFormulario();
                carregarLivros();
            } else view.mostrarErro("Livro nao encontrado.");
        } catch (SQLException ex) { view.mostrarFalha("Erro ao excluir livro: " + ex.getMessage()); }
    }

    private void pesquisarLivros(String termo) {
        try {
            List<Livro> livros = termo == null || termo.isBlank()
                    ? livroDAO.listarTodos() : livroDAO.pesquisar(termo);
            view.exibirLivros(livros);
            if (livros.isEmpty()) view.mostrarMensagem("Nenhum livro encontrado para a pesquisa informada.");
        } catch (SQLException ex) { view.mostrarFalha("Erro ao pesquisar livros: " + ex.getMessage()); }
    }

    private void consultarLivro(int id) {
        if (id <= 0) { view.mostrarErro("Informe um ID maior que zero."); return; }
        try {
            Optional<Livro> resultado = livroDAO.buscarPorId(id);
            if (resultado.isPresent()) {
                view.exibirLivros(List.of(resultado.get()));
                view.preencherFormulario(resultado.get());
            } else {
                view.exibirLivros(List.of());
                view.mostrarMensagem("Nao existe livro cadastrado com o ID " + id + ".");
            }
        } catch (SQLException ex) { view.mostrarFalha("Erro ao consultar livro: " + ex.getMessage()); }
    }

    private boolean validar(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()
                || livro.getAutor() == null || livro.getAutor().isBlank()
                || livro.getEditora() == null || livro.getEditora().isBlank()
                || livro.getIsbn() == null || livro.getIsbn().isBlank()) {
            view.mostrarErro("Titulo, autor, editora e ISBN sao obrigatorios."); return false;
        }
        int anoAtual = Year.now().getValue();
        if (livro.getAnoPublicacao() < 1000 || livro.getAnoPublicacao() > anoAtual + 1) {
            view.mostrarErro("Informe um ano de publicacao valido."); return false;
        }
        if (livro.getQuantidade() < 0) {
            view.mostrarErro("A quantidade disponivel nao pode ser negativa."); return false;
        }
        return true;
    }
}
