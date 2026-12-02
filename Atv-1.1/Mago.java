public class Mago extends Heroi {

    public Mago(String nome, int nivel) {
        super(nome, nivel, 90, 30, 5);
    }

    @Override
    public String getClasse() {
        return "Mago";
    }

    @Override
    public String habilidadeEspecial() {
        return "Bola de Fogo - causa dano em área";
    }
}
