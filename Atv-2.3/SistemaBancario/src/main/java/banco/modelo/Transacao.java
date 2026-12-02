package banco.modelo;

import java.time.LocalDateTime;

/**
 * MODELO: uma linha do extrato. Cada movimentação da conta gera uma Transacao.
 * Valor positivo = entrada de dinheiro; valor negativo = saída.
 *
 * Aluno: NOME DO ALUNO
 */
public class Transacao {

    private String descricao;
    private double valor;
    private LocalDateTime data;
    private double saldoApos; // saldo da conta logo depois desta movimentação

    public Transacao(String descricao, double valor, double saldoApos) {
        this.descricao = descricao;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.data = LocalDateTime.now(); // momento em que a transação foi criada
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public double getSaldoApos() {
        return saldoApos;
    }

    public void setSaldoApos(double saldoApos) {
        this.saldoApos = saldoApos;
    }
}
