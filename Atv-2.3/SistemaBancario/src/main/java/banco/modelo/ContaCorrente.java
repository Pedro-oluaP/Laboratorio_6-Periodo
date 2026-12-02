package banco.modelo;

/**
 * MODELO: conta corrente. Herda tudo de Conta e acrescenta um LIMITE de
 * cheque especial: o cliente pode sacar mais do que tem, até esse limite.
 *
 * Aluno: NOME DO ALUNO
 */
public class ContaCorrente extends Conta {

    private double limite;

    public ContaCorrente(int numero, Cliente titular) {
        super(numero, titular);
        this.limite = 500.0; // limite padrão de cheque especial
    }

    @Override
    public double getLimiteSaque() {
        return getSaldo() + limite; // saldo disponível + cheque especial
    }

    @Override
    public String getTipo() {
        return "Corrente";
    }

    public double getLimite() {
        return limite;
    }

    public void setLimite(double limite) {
        this.limite = limite;
    }
}
