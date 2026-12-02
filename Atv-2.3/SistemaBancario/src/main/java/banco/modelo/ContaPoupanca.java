package banco.modelo;

/**
 * MODELO: conta poupança. Herda de Conta, não tem cheque especial (só pode
 * sacar o que tem) e rende juros sobre o saldo.
 *
 * Aluno: NOME DO ALUNO
 */
public class ContaPoupanca extends Conta {

    public ContaPoupanca(int numero, Cliente titular) {
        super(numero, titular);
    }

    @Override
    public double getLimiteSaque() {
        return getSaldo(); // sem limite extra
    }

    @Override
    public String getTipo() {
        return "Poupança";
    }

    /**
     * Credita o rendimento sobre o saldo atual.
     * @param taxa taxa em forma decimal (0.005 = 0,5%)
     */
    public void aplicarRendimento(double taxa) {
        double rendimento = getSaldo() * taxa;
        if (rendimento <= 0) {
            throw new IllegalArgumentException("A conta não tem saldo para render.");
        }
        creditar(rendimento, "Rendimento");
    }
}
