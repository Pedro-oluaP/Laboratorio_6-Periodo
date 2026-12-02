import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Atividade 03 (Extra) - Sistema bancário simples.
 * O programa se encerra quando o usuário encerra a conta.
 */
public class SistemaBancario {

    private static final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            System.out.println("========================================");
            System.out.println("          SISTEMA BANCÁRIO");
            System.out.println("========================================");

            Conta conta = criarConta();

            System.out.println("\nConta criada com sucesso!");
            System.out.println("----------------------------------------");
            System.out.println(conta);
            System.out.println("----------------------------------------");

            while (conta.isAtiva()) {
                exibirMenu();
                int opcao = lerInteiro("Escolha uma opção: ");
                executarOpcao(opcao, conta);
            }

            System.out.println("\nConta encerrada. Obrigado por utilizar o sistema!");

        } catch (NoSuchElementException e) {
            // Entrada finalizada inesperadamente (ex.: Ctrl+D)
            System.out.println("\nEntrada finalizada. Encerrando o programa.");
        } finally {
            entrada.close();
        }
    }

    // ---------- Criação da conta ----------
    private static Conta criarConta() {
        System.out.println("\n--- Criação de conta ---");

        String titular = lerTexto("Nome do titular: ");
        String banco = lerTexto("Banco: ");
        String agencia = lerAgencia();
        TipoConta tipo = lerTipoConta();
        int numero = 10000 + (int) (Math.random() * 90000);

        return new Conta(banco, agencia, numero, titular, tipo);
    }

    private static void exibirMenu() {
        System.out.println("\n========== MENU ==========");
        System.out.println("1 - Creditar (depositar)");
        System.out.println("2 - Debitar (sacar)");
        System.out.println("3 - Consultar saldo");
        System.out.println("4 - Encerrar conta");
        System.out.println("==========================");
    }

    private static void executarOpcao(int opcao, Conta conta) {
        try {
            switch (opcao) {
                case 1:
                    double deposito = lerValor("Valor a creditar: R$ ");
                    conta.creditar(deposito);
                    System.out.printf("Crédito de R$ %.2f realizado com sucesso.%n", deposito);
                    break;
                case 2:
                    double saque = lerValor("Valor a debitar: R$ ");
                    conta.debitar(saque);
                    System.out.printf("Débito de R$ %.2f realizado com sucesso.%n", saque);
                    break;
                case 3:
                    System.out.printf("Saldo atual: R$ %.2f%n", conta.consultarSaldo());
                    break;
                case 4:
                    confirmarEncerramento(conta);
                    break;
                default:
                    System.out.println("Opção inválida! Escolha um número de 1 a 4.");
            }
        } catch (OperacaoBancariaException e) {
            System.out.println("Operação não realizada: " + e.getMessage());
        }
    }

    private static void confirmarEncerramento(Conta conta) throws OperacaoBancariaException {
        String resposta = lerTexto("Tem certeza que deseja encerrar a conta? (S/N): ");
        if (resposta.equalsIgnoreCase("S")) {
            conta.encerrar();
        } else {
            System.out.println("Encerramento cancelado.");
        }
    }

    // ---------- Métodos de proteção das entradas ----------

    // Lê um texto que não pode ser vazio
    private static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Entrada inválida! O campo não pode ficar vazio.");
        }
    }

    // Lê um número inteiro, repetindo até o usuário digitar corretamente
    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite apenas números inteiros.");
            }
        }
    }

    // Lê um valor monetário (aceita vírgula ou ponto)
    private static double lerValor(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = entrada.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(texto);
                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new NumberFormatException();
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite um valor numérico (ex.: 150.50).");
            }
        }
    }

    // A agência deve ter exatamente 4 dígitos
    private static String lerAgencia() {
        while (true) {
            System.out.print("Agência (4 dígitos): ");
            String agencia = entrada.nextLine().trim();
            if (agencia.matches("\\d{4}")) {
                return agencia;
            }
            System.out.println("Agência inválida! Informe exatamente 4 números.");
        }
    }

    private static TipoConta lerTipoConta() {
        while (true) {
            System.out.println("Tipo de conta:");
            System.out.println("  1 - Conta Corrente");
            System.out.println("  2 - Conta Poupança");
            System.out.println("  3 - Conta Salário");
            int opcao = lerInteiro("Escolha o tipo: ");
            switch (opcao) {
                case 1:
                    return TipoConta.CORRENTE;
                case 2:
                    return TipoConta.POUPANCA;
                case 3:
                    return TipoConta.SALARIO;
                default:
                    System.out.println("Tipo inválido! Escolha 1, 2 ou 3.");
            }
        }
    }
}
