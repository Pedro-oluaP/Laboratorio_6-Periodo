package banco.dados;

import banco.modelo.Cliente;
import banco.modelo.Conta;
import banco.modelo.ContaCorrente;
import banco.modelo.ContaPoupanca;
import java.util.ArrayList;

/**
 * Guarda os dados do sistema em memória (ArrayList) e concentra as regras
 * de cadastro. É um Singleton: existe uma única instância, compartilhada por
 * todas as telas, então um cliente cadastrado numa tela aparece nas outras.
 *
 * Os dados duram só enquanto o programa está aberto.
 *
 * Aluno: NOME DO ALUNO
 */
public class Banco {

    private static final Banco INSTANCIA = new Banco();

    private final ArrayList<Cliente> clientes = new ArrayList<>();
    private final ArrayList<Conta> contas = new ArrayList<>();
    private int proximoNumeroConta = 1001;

    private Banco() {
    }

    public static Banco getInstancia() {
        return INSTANCIA;
    }

    /**
     * Cadastra um cliente.
     * @throws IllegalArgumentException se o CPF for inválido ou já cadastrado
     */
    public Cliente cadastrarCliente(String nome, String cpf) {
        String digitos = cpf.replaceAll("\\D", ""); // remove pontos, traço e espaços
        if (digitos.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 dígitos.");
        }
        for (Cliente c : clientes) {
            if (c.getCpf().equals(digitos)) {
                throw new IllegalArgumentException("Já existe um cliente com este CPF.");
            }
        }
        Cliente cliente = new Cliente(nome, digitos);
        clientes.add(cliente);
        return cliente;
    }

    /** Abre uma conta (corrente ou poupança) para o cliente. */
    public Conta abrirConta(Cliente titular, boolean poupanca) {
        int numero = proximoNumeroConta++;
        Conta conta = poupanca
                ? new ContaPoupanca(numero, titular)
                : new ContaCorrente(numero, titular);
        contas.add(conta);
        return conta;
    }

    /** Quantas contas o cliente possui. */
    public int contarContas(Cliente cliente) {
        int total = 0;
        for (Conta c : contas) {
            if (c.getTitular() == cliente) {
                total++;
            }
        }
        return total;
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public ArrayList<Conta> getContas() {
        return contas;
    }
}
