BIBLIOTECA DESKTOP - CONHECIMENTO PARA TODOS

Projeto Java Swing com Ant, JDBC e MySQL para a primeira etapa do trabalho.

Estrutura principal:
- src/model: Usuario e Livro
- src/view: LoginView, MenuPrincipalView e LivroView
- src/controller: LoginController, MenuPrincipalController e LivroController
- src/dao: UsuarioDAO e LivroDAO
- src/factory: ConnectionFactory (Factory)
- src/database: DatabaseConnection (Singleton)
- src/util: PasswordUtil (hash PBKDF2)
- database/biblioteca_db.sql: criacao de schema, tabelas e registros iniciais
- screenshots/: capturas demonstrativas das telas

Comece lendo COMO_EXECUTAR.txt e DOCUMENTACAO_PADROES.txt.
Abra esta pasta como projeto no NetBeans (File > Open Project).
A aplicacao normal inicia em Main.java e exige MySQL + MySQL Connector/J.
