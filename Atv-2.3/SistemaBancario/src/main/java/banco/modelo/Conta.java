package banco.modelo;

import java.util.ArrayList;

/**
 * MODELO: classe ABSTRATA que representa uma conta bancária.
 *
 * Guarda o que é comum a todo tipo de conta (número, titular, saldo, extrato)
 * e as operações básicas (depositar, sacar, transferir). O que muda de um tipo
 * de conta para outro (quanto pode sacar e o nome do tipo) fica nas subclasses
 * ContaCorrente e ContaPoupanca (herança + polimorfismo).
 *
 * O saldo é privado: ninguém altera o saldo "no braço". Só os métodos desta
 * classe mexem nele, e todos registram a movimentação no extrato.
 *
 * Aluno: NOME DO ALUNO
 */
public abstract class Conta {

    private final int numero;
    private Cliente titular;
    private double saldo;
    private final ArrayList<Transacao> extrato = new ArrayList<>();

    protected Conta(int numero, Cliente titular) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = 0.0; // toda conta nasce com saldo zero
    }

    // ---------- métodos que cada tipo de conta define ----------

    /** Valor máximo que pode sair da conta (saldo + eventual limite). */
    public abstract double getLimiteSaque();

    /** Nome do tipo da conta, exibido nas telas. */
    public abstract String getTipo();

    // ---------- operações ----------

    /** Deposita dinheiro na conta. */
    public void depositar(double valor) {
        validarValor(valor);
        saldo += valor;
        registrar("Depósito", valor);
    }

    /** Saca dinheiro da conta, respeitando o limite de cada tipo de conta. */
    public void sacar(double valor) throws SaldoInsuficienteException {
        validarValor(valor);
        verificarLimite(valor);
        saldo -= valor;
        registrar("Saque", -valor);
    }

    /** Transfere dinheiro desta conta para outra (debita aqui, credita lá). */
    public void transferir(Conta destino, double valor) throws SaldoInsuficienteException {
        if (destino == this) {
            throw new IllegalArgumentException("A conta de origem e a de destino são a mesma.");
        }
        validarValor(valor);
        verificarLimite(valor);

        saldo -= valor;
        registrar("Transferência enviada para a conta " + destino.numero, -valor);

        destino.saldo += valor;
        destino.registrar("Transferência recebida da conta " + numero, valor);
    }

    /** Usado pelas subclasses para creditar valores (ex.: rendimento). */
    protected void creditar(double valor, String descricao) {
        saldo += valor;
        registrar(descricao, valor);
    }

    // ---------- métodos internos ----------

    private void validarValor(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }

    private void verificarLimite(double valor) throws SaldoInsuficienteException {
        if (valor > getLimiteSaque()) {
            throw new SaldoInsuficienteException("Saldo insuficiente para esta operação.");
        }
    }

    /** Cria uma Transacao e a guarda no extrato (ArrayList). */
    private void registrar(String descricao, double valor) {
        extrato.add(new Transacao(descricao, valor, saldo));
    }

    // ---------- getters e setters ----------

    public int getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public void setTitular(Cliente titular) {
        this.titular = titular;
    }

    public double getSaldo() {
        return saldo;
    }

    public ArrayList<Transacao> getExtrato() {
        return extrato;
    }

    /** Texto exibido automaticamente nos JComboBox. */
    @Override
    public String toString() {
        return "Conta " + numero + " - " + titular.getNome() + " (" + getTipo() + ")";
    }
}
