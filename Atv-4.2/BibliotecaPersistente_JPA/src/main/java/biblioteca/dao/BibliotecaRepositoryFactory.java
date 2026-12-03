package biblioteca.dao;

/** Seleciona a implementação sem acoplar as telas ao mecanismo de persistência. */
public final class BibliotecaRepositoryFactory {
    private BibliotecaRepositoryFactory() { }
    public static BibliotecaRepository criar() {
        String modo = System.getProperty("biblioteca.persistencia", "jpa").trim().toLowerCase();
        if ("demo".equals(modo)) return new BibliotecaDAODemo();
        if ("jdbc".equals(modo)) return new BibliotecaDAOJDBC();
        return new BibliotecaDAOJPA();
    }
}
