public class Professor extends Membro {

    private String departamento;

    public Professor(int id, String nome, String email, String departamento) {
        super(id, nome, email);
        this.departamento = departamento;
    }

    public String getDepartamento() {
        return departamento;
    }

    @Override
    public int getLimiteEmprestimos() {
        return 5;
    }

    @Override
    public int getPrazoDias() {
        return 15;
    }

    @Override
    public String getTipo() {
        return "Professor - " + departamento;
    }
}
