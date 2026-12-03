package biblioteca.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexões JDBC da implementação alternativa, por parâmetros externos. */
public final class ConnectionFactory {
    private ConnectionFactory() { }
    public static Connection getConnection() throws SQLException {
        String url = System.getProperty("biblioteca.db.url",
                "jdbc:mysql://localhost:3306/biblioteca?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = System.getProperty("biblioteca.db.user", "root");
        String password = System.getProperty("biblioteca.db.password", "");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException ex) { throw new SQLException("MySQL Connector/J não foi encontrado no classpath.", ex); }
        return DriverManager.getConnection(url, user, password);
    }
}
