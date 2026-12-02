package banco.visao;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Funções de apoio das telas: formatar dinheiro/datas e ler valores digitados.
 *
 * Aluno: NOME DO ALUNO
 */
public final class Formatador {

    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(BR);
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Formatador() {
    }

    /** 1500.5 -> "R$ 1.500,50" */
    public static String moeda(double valor) {
        return MOEDA.format(valor);
    }

    /**
     * Converte o texto digitado em número. Aceita "1500,50" e "1500.50".
     * @throws NumberFormatException se o texto não for um número
     */
    public static double lerValor(String texto) {
        String t = texto.trim();
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", "."); // "1.500,50" -> "1500.50"
        }
        return Double.parseDouble(t);
    }
}
