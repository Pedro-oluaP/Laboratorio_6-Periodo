public class Estudante extends Membro {

    private String curso;

    public Estudante(int id, String nome, String email, String curso) {
        super(id, nome, email);
        this.curso = curso;
    }

    public String getCurso() {
        return curso;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 3;
    }

    @Override
    public int getPrazoDias() {
        return 7;
    }

    @Override
    public String getTipo() {
        return "Estudante - " + curso;
    }
}
