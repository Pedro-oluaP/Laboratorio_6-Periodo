public class Guerreiro extends Heroi {

    public Guerreiro(String nome, int nivel) {
        super(nome, nivel, 150, 20, 15);
    }

    @Override
    public String getClasse() {
        return "Guerreiro";
    }

    @Override
    public String habilidadeEspecial() {
        return "Golpe Brutal - causa dano massivo em um inimigo";
    }
}
