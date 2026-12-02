/**
 * Representa uma conta bancária.
 */
public class Conta {

    private String banco;
    private String agencia;
    private int numero;
    private String titular;
    private TipoConta tipo;
    private double saldo;
    private boolean ativa;

    public Conta(String banco, String agencia, int numero, String titular, TipoConta tipo) {
        this.banco = banco;
        this.agencia = agencia;
        this.numero = numero;
        this.titular = titular;
        this.tipo = tipo;
        this.saldo = 0.0;
        this.ativa = true;
    }

    public void creditar(double valor) throws OperacaoBancariaException {
        verificarConta();
        validarValor(valor);
        saldo += valor;
    }

    public void debitar(double valor) throws OperacaoBancariaException {
        verificarConta();
        validarValor(valor);
        if (valor > saldo) {
            throw new OperacaoBancariaException(
                    String.format("Saldo insuficiente. Saldo atual: R$ %.2f", saldo));
        }
        saldo -= valor;
    }

    public double consultarSaldo() throws OperacaoBancariaException {
        verificarConta();
        return saldo;
    }

    /**
     * Encerra a conta. Só é permitido com saldo zerado.
     */
    public void encerrar() throws OperacaoBancariaException {
        verificarConta();
        if (saldo > 0) {
            throw new OperacaoBancariaException(String.format(
                    "Não é possível encerrar a conta com saldo de R$ %.2f. "
                    + "Saque todo o valor antes de encerrar.", saldo));
        }
        ativa = false;
    }

    private void verificarConta() throws OperacaoBancariaException {
        if (!ativa) {
            throw new OperacaoBancariaException("A conta está encerrada.");
        }
    }

    private void validarValor(double valor) throws OperacaoBancariaException {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new OperacaoBancariaException("Valor inválido.");
        }
        if (valor <= 0) {
            throw new OperacaoBancariaException("O valor deve ser maior que zero.");
        }
    }

    public String getBanco() {
        return banco;
    }

    public String getAgencia() {
        return agencia;
    }

    public int getNumero() {
        return numero;
    }

    public String getTitular() {
        return titular;
    }

    public TipoConta getTipo() {
        return tipo;
    }

    public boolean isAtiva() {
        return ativa;
    }

    @Override
    public String toString() {
        return "Banco: " + banco
                + "\nAgência: " + agencia
                + "\nConta: " + numero
                + "\nTipo: " + tipo.getDescricao()
                + "\nTitular: " + titular
                + "\nSituação: " + (ativa ? "Ativa" : "Encerrada");
    }
}
