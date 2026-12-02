/**
 * Exceção própria para erros em operações bancárias.
 */
public class OperacaoBancariaException extends Exception {

    public OperacaoBancariaException(String mensagem) {
        super(mensagem);
    }
}
