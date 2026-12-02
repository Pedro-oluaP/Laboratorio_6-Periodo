/**
 * Classe base que representa um herói de um jogo.
 */
public abstract class Heroi {

    private String nome;
    private int nivel;
    private int vida;
    private int ataque;
    private int defesa;

    public Heroi(String nome, int nivel, int vida, int ataque, int defesa) {
        this.nome = nome;
        this.nivel = nivel;
        this.vida = vida;
        this.ataque = ataque;
        this.defesa = defesa;
    }

    // Cada tipo de herói tem sua própria classe e habilidade especial
    public abstract String getClasse();

    public abstract String habilidadeEspecial();

    public void exibirInformacoes() {
        System.out.println("Nome:    " + nome);
        System.out.println("Classe:  " + getClasse());
        System.out.println("Nível:   " + nivel);
        System.out.println("Vida:    " + vida);
        System.out.println("Ataque:  " + ataque);
        System.out.println("Defesa:  " + defesa);
        System.out.println("Especial: " + habilidadeEspecial());
        System.out.println("----------------------------------------");
    }

    public void subirNivel() {
        nivel++;
        vida += 10;
        ataque += 2;
        defesa += 1;
        System.out.println(nome + " subiu para o nível " + nivel + "!");
    }

    // Getters e Setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getNivel() {
        return nivel;
    }

    public int getVida() {
        return vida;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefesa() {
        return defesa;
    }
}
