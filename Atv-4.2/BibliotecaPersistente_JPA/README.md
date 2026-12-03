# BibliotecaPersistente - evolução com JPA/Hibernate

Projeto Java Swing para NetBeans, com arquitetura MVC e persistência selecionável. A implementação padrão é JPA/Hibernate; a implementação JDBC da primeira etapa foi preservada para comparação.

**Mudança de build:** a primeira etapa foi criada como projeto Ant sem Maven. Para esta evolução, o projeto foi reorganizado como Maven no NetBeans, pois Hibernate/JPA possui várias dependências transitivas que o Maven resolve automaticamente. A especificação 4.2 não determina o tipo de build. Se a avaliação exigir manter Ant, use os mesmos fontes e configure manualmente no projeto Ant os JARs indicados no `pom.xml` e suas dependências transitivas.

## Requisitos

- JDK 17 ou superior (o projeto foi preparado para Java 17+).
- NetBeans com suporte a projetos Maven.
- Maven 3.9+ (o NetBeans pode baixar as dependências automaticamente).
- MySQL Server 8.0 ou superior e usuário com permissão no banco `biblioteca`.

## Abrir no NetBeans

1. Extraia a pasta `BibliotecaPersistente_JPA`.
2. No NetBeans, selecione **File > Open Project** e abra a pasta que contém `pom.xml`.
3. Aguarde o download das dependências Maven (Hibernate, MySQL Connector/J e SLF4J).
4. No MySQL Workbench, abra e execute `sql/biblioteca_schema.sql` para um banco novo.
5. Se já possui o banco da primeira entrega, faça backup e execute uma única vez `sql/01_migracao_da_primeira_entrega.sql`.
6. Ajuste usuário e senha pelas propriedades JVM abaixo ou em `JpaUtil.java`.
7. Execute o projeto pela ação **Run Project** do NetBeans. A aplicação usa JPA/Hibernate por padrão.

## Configuração de conexão

A unidade de persistência está em `src/main/resources/META-INF/persistence.xml` com nome `bibliotecaPU`. O arquivo usa `hibernate.hbm2ddl.auto=validate`: o Hibernate valida o esquema e não altera tabelas automaticamente.

É recomendado passar a conexão como opções da JVM, sem gravar senhas no repositório:

```text
-Dbiblioteca.db.url=jdbc:mysql://localhost:3306/biblioteca?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
-Dbiblioteca.db.user=root
-Dbiblioteca.db.password=sua_senha
```

No NetBeans: **Project Properties > Actions > Run Project > Set Properties** (ou Configure na configuração de execução) e informe as propriedades em **VM Options**.

## Escolher o mecanismo de persistência

- Padrão: `-Dbiblioteca.persistencia=jpa` (JPA/Hibernate).
- Comparação: `-Dbiblioteca.persistencia=jdbc` (JDBC/PreparedStatement).
- Demonstração: `-Dbiblioteca.persistencia=demo` (dados em memória, não persistidos). Alternativamente execute a classe `biblioteca.DemoApp`.

A interface Swing depende somente de `BibliotecaRepository`; não importa `EntityManager`, SQL ou classes específicas de Hibernate/JDBC.

## Dependências gerenciadas pelo Maven

- Hibernate ORM `7.4.17.Final` (JPA/Jakarta Persistence 3.2).
- MySQL Connector/J `26.10.0`.
- SLF4J Simple `2.0.17`.
- JUnit Jupiter `5.11.4` para testes.

As bibliotecas transitivas são resolvidas pelo Maven. Não é necessário adicionar JARs individualmente nas Libraries do projeto.

## Arquitetura e pacotes

- `biblioteca.ui`: telas Swing e navegação.
- `biblioteca.dao`: contrato `BibliotecaRepository`, `LivroDAOJPA`, `BibliotecaDAOJPA`, `BibliotecaDAOJDBC` e repositório de demonstração.
- `biblioteca.model`: entidades `Livro`, `Usuario` e `Emprestimo`; `Membro` é um DTO de interface compatível com a primeira etapa.
- `biblioteca.persistence`: inicialização e ciclo de vida do `EntityManagerFactory`.
- `biblioteca.db`: fábrica de conexão usada apenas pelo JDBC.

## Modelo de dados e regra de empréstimo

`Usuario` mapeia a tabela antiga `membro`, para evitar duplicar pessoas. `Emprestimo` possui `ManyToOne` para `Livro` e `Usuario`. A tabela `livro` contém `quantidade_total` e `quantidade_disponivel`; ao emprestar, a disponibilidade diminui em transação, e ao devolver, aumenta. Não se permite excluir livro ou membro com histórico de empréstimos.

## Testes e evidências

- `src/test/java/biblioteca/BibliotecaDAOJPAIntegrationTest.java` executa integração JPA/Hibernate com H2 em memória, cobrindo CRUD de livros e o ciclo de empréstimo/devolução.
- `src/test/java/biblioteca/TesteFluxoEmprestimoDemo.java` valida também as regras do repositório em memória. Execute **Test Project** no NetBeans ou `mvn test`.
- As imagens na pasta `evidencias` mostram a interface em modo de demonstração, não a execução com MySQL/JPA. Para evidência de persistência real, configure MySQL, rode o projeto no modo padrão JPA, cadastre um livro, feche a aplicação, abra-a novamente e confirme que o registro continua presente.

## Nota de validação

O código-fonte e os arquivos de configuração foram gerados e inspecionados nesta entrega. O ambiente de preparação não disponibilizou acesso ao Maven Central nem a um servidor MySQL; portanto, a resolução das dependências e a integração JPA/MySQL em execução devem ser verificadas no NetBeans local. Não interprete as capturas do modo demo como evidência de gravação real no banco.
