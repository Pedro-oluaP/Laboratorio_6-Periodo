public class Arqueiro extends Heroi {

    public Arqueiro(String nome, int nivel) {
        super(nome, nivel, 110, 25, 8);
    }

    @Override
    public String getClasse() {
        return "Arqueiro";
    }

    @Override
    public String habilidadeEspecial() {
        return "Chuva de Flechas - ataca vários inimigos à distância";
    }
}
