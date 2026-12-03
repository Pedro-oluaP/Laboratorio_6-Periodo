package biblioteca.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza a configuração e a abertura de conexões JDBC com MySQL. */
public final class ConnectionFactory {
    // Altere estes valores conforme a instalação local do MySQL.
    private static final String URL = System.getProperty("biblioteca.db.url",
            "jdbc:mysql://localhost:3306/biblioteca?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = System.getProperty("biblioteca.db.user", "root");
    private static final String PASSWORD = System.getProperty("biblioteca.db.password", "");

    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        try {
            // O driver Connector/J deve estar adicionado às Libraries do projeto no NetBeans.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL não encontrado. Adicione o MySQL Connector/J em Project Properties > Libraries.", ex);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
