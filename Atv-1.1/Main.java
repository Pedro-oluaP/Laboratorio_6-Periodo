import java.util.ArrayList;
import java.util.List;

/**
 * Atividade 01 - Lista de heróis de um jogo.
 */
public class Main {

    public static void main(String[] args) {

        List<Heroi> herois = new ArrayList<>();

        herois.add(new Guerreiro("Thorin", 5));
        herois.add(new Mago("Merlin", 7));
        herois.add(new Arqueiro("Legolas", 6));

        System.out.println("========== LISTA DE HERÓIS ==========");
        for (Heroi h : herois) {
            h.exibirInformacoes();
        }

        System.out.println("\n========== SUBINDO DE NÍVEL ==========");
        herois.get(0).subirNivel();
        herois.get(1).subirNivel();

        System.out.println("\n========== LISTA ATUALIZADA ==========");
        for (Heroi h : herois) {
            h.exibirInformacoes();
        }

        System.out.println("Total de heróis: " + herois.size());
    }
}
