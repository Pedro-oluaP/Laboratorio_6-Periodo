-- Biblioteca Desktop - MySQL 8+
-- Usuarios de demonstracao: senha dos dois e Biblioteca@123
-- As senhas sao hashes PBKDF2-HMAC-SHA256; nenhuma senha em texto puro e armazenada.

CREATE DATABASE IF NOT EXISTS biblioteca_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE biblioteca_db;

CREATE TABLE IF NOT EXISTS usuario (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS livro (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    editora VARCHAR(100) NOT NULL,
    ano_publicacao INT NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    quantidade INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_livro_isbn (isbn),
    KEY idx_livro_titulo (titulo),
    KEY idx_livro_autor (autor),
    CONSTRAINT chk_livro_ano CHECK (ano_publicacao BETWEEN 1000 AND 2100),
    CONSTRAINT chk_livro_quantidade CHECK (quantidade >= 0)
) ENGINE=InnoDB;

-- A senha Biblioteca@123 foi transformada com PBKDF2-HMAC-SHA256, 120.000 iteracoes.
INSERT INTO usuario (id, nome, email, senha) VALUES
(1, 'Administrador', 'admin@biblioteca.com', 'pbkdf2$120000$YeiG9O5RbeXaakyB1XMZIw==$QvzaNLxzs78LMfxqVCtDqnEzABctL/ljpbvWTSY/0Y0='),
(2, 'Voluntario', 'voluntario@biblioteca.com', 'pbkdf2$120000$tx6oh43VxNlB21yn+eHdKg==$VFl5wuBnc3fABVHuNtidKWs0ikXDKb6aIxMqdIF3jgk=')
ON DUPLICATE KEY UPDATE nome = VALUES(nome), senha = VALUES(senha);

INSERT INTO livro (id, titulo, autor, editora, ano_publicacao, isbn, quantidade) VALUES
(1, 'O Pequeno Principe', 'Antoine de Saint-Exupery', 'Agir', 1943, '9788522005230', 7),
(2, 'Dom Casmurro', 'Machado de Assis', 'Principis', 1899, '9786555520011', 4),
(3, 'Capitaes da Areia', 'Jorge Amado', 'Companhia das Letras', 1937, '9788535914061', 3),
(4, 'A Hora da Estrela', 'Clarice Lispector', 'Rocco', 1977, '9788532508126', 5),
(5, 'Quarto de Despejo', 'Carolina Maria de Jesus', 'Atica', 1960, '9788508171279', 2)
ON DUPLICATE KEY UPDATE
  titulo = VALUES(titulo), autor = VALUES(autor), editora = VALUES(editora),
  ano_publicacao = VALUES(ano_publicacao), quantidade = VALUES(quantidade);
