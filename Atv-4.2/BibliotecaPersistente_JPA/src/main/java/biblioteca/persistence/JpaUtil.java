package biblioteca.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

/** Centraliza a criação do EntityManagerFactory e a configuração do MySQL. */
public final class JpaUtil {
    private static EntityManagerFactory factory;

    private JpaUtil() { }

    public static synchronized EntityManagerFactory getFactory() {
        if (factory == null || !factory.isOpen()) {
            Map<String, Object> configuracoes = new HashMap<>();
            configuracoes.put("jakarta.persistence.jdbc.url", System.getProperty("biblioteca.db.url",
                    "jdbc:mysql://localhost:3306/biblioteca?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));
            configuracoes.put("jakarta.persistence.jdbc.user", System.getProperty("biblioteca.db.user", "root"));
            configuracoes.put("jakarta.persistence.jdbc.password", System.getProperty("biblioteca.db.password", ""));
            configuracoes.put("jakarta.persistence.jdbc.driver", System.getProperty("biblioteca.db.driver", "com.mysql.cj.jdbc.Driver"));
            configuracoes.put("hibernate.dialect", System.getProperty("biblioteca.hibernate.dialect", "org.hibernate.dialect.MySQLDialect"));
            String unidade = System.getProperty("biblioteca.jpa.unit", "bibliotecaPU");
            factory = Persistence.createEntityManagerFactory(unidade, configuracoes);
        }
        return factory;
    }

    public static EntityManager novoEntityManager() { return getFactory().createEntityManager(); }

    public static synchronized void fechar() {
        if (factory != null && factory.isOpen()) factory.close();
        factory = null;
    }
}
