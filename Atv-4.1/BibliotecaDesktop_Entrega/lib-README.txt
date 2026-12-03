DEPENDENCIA EXTERNA - MYSQL CONNECTOR/J

Este projeto usa JDBC e deve ser executado com o driver oficial MySQL Connector/J.
O driver nao foi embutido no ZIP: baixe o arquivo JAR no site oficial da Oracle/MySQL.

No NetBeans:
1. Clique com o botao direito no projeto BibliotecaDesktop.
2. Abra Properties > Libraries.
3. Clique em Add JAR/Folder.
4. Selecione mysql-connector-j-<versao>.jar.
5. Confirme em OK.

A classe ConnectionFactory carrega com.mysql.cj.jdbc.Driver em tempo de execucao.
