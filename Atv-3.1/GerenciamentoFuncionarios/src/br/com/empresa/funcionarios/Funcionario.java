package br.com.empresa.funcionarios;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Representa um funcionário cadastrado no sistema. */
public class Funcionario {
    private int id;
    private String nome;
    private String cargo;
    private LocalDate dataContratacao;
    private BigDecimal salario;

    public Funcionario() { }

    public Funcionario(int id, String nome, String cargo, LocalDate dataContratacao, BigDecimal salario) {
        this.id = id;
        this.nome = nome;
        this.cargo = cargo;
        this.dataContratacao = dataContratacao;
        this.salario = salario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public LocalDate getDataContratacao() { return dataContratacao; }
    public void setDataContratacao(LocalDate dataContratacao) { this.dataContratacao = dataContratacao; }
    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }
}
