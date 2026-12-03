package br.com.cadastroalunos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza a configuracao e a abertura de conexoes JDBC com o MySQL. */
public final class ConnectionFactory {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/escola?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "";

    private ConnectionFactory() {
        // Evita instanciacao.
    }

    /**
     * Abre uma conexao com o banco escola.
     *
     * As variaveis de ambiente CADASTRO_DB_URL, CADASTRO_DB_USER e
     * CADASTRO_DB_PASSWORD podem sobrescrever os valores padrao.
     */
    public static Connection getConnection() throws SQLException {
        String url = valorConfigurado("CADASTRO_DB_URL", URL_PADRAO);
        String usuario = valorConfigurado("CADASTRO_DB_USER", USUARIO_PADRAO);
        String senha = valorConfigurado("CADASTRO_DB_PASSWORD", SENHA_PADRAO);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "Driver MySQL nao encontrado. Adicione o MySQL Connector/J em "
                    + "Project Properties > Libraries > Add JAR/Folder.", ex);
        }

        return DriverManager.getConnection(url, usuario, senha);
    }

    private static String valorConfigurado(String variavel, String padrao) {
        String valor = System.getenv(variavel);
        return (valor == null) ? padrao : valor;
    }
}
