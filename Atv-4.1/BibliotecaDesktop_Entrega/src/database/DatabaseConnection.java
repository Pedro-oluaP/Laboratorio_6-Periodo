package database;

import factory.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;

/** Singleton do gerenciador de acesso a conexoes. Cada chamada abre uma conexao JDBC nova. */
public final class DatabaseConnection {
    private static final DatabaseConnection INSTANCE = new DatabaseConnection();

    private DatabaseConnection() { }

    public static DatabaseConnection getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        return ConnectionFactory.getConnection();
    }
}
