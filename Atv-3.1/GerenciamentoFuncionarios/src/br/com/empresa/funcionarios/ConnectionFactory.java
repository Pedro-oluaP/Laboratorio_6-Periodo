package br.com.empresa.funcionarios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza a configuração e a abertura da conexão JDBC com o MySQL. */
public final class ConnectionFactory {
    private static final String URL = System.getProperty(
            "db.url", "jdbc:mysql://localhost:3306/empresa_rh?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true");
    private static final String USUARIO = System.getProperty("db.user", "root");
    private static final String SENHA = System.getProperty("db.password", "");

    private ConnectionFactory() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver MySQL Connector/J não encontrado. Adicione o arquivo JAR em Libraries no NetBeans.", ex);
        }
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
