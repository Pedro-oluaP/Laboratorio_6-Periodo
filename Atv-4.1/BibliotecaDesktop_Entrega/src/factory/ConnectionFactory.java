package factory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Factory responsavel por centralizar a configuracao e a criacao das conexoes JDBC. */
public final class ConnectionFactory {
    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        String url = setting("biblioteca.db.url", "BIBLIOTECA_DB_URL",
                "jdbc:mysql://localhost:3306/biblioteca_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
        String user = setting("biblioteca.db.user", "BIBLIOTECA_DB_USER", "root");
        String password = setting("biblioteca.db.password", "BIBLIOTECA_DB_PASSWORD", "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL Connector/J nao encontrado. Adicione o arquivo mysql-connector-j.jar em Project Properties > Libraries.", ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String property, String environment, String fallback) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(environment);
        return value == null || value.isBlank() ? fallback : value;
    }
}
