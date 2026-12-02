package banco.modelo;

/**
 * Exceção lançada quando uma operação (saque ou transferência) pede mais
 * dinheiro do que a conta permite.
 *
 * Aluno: NOME DO ALUNO
 */
public class SaldoInsuficienteException extends Exception {

    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
