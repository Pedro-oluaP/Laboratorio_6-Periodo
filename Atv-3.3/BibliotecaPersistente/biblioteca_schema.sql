-- Sistema de Biblioteca com Persistência
-- Execute no MySQL Workbench ou no cliente mysql.

CREATE DATABASE IF NOT EXISTS biblioteca
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE biblioteca;

CREATE TABLE IF NOT EXISTS livro (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(200) NULL,
    ano INT NULL,
    isbn VARCHAR(50) NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS membro (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(200) NOT NULL,
    matricula VARCHAR(50) NOT NULL,
    contato VARCHAR(100) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_membro_matricula UNIQUE (matricula)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS emprestimo (
    id INT NOT NULL AUTO_INCREMENT,
    livro_id INT NOT NULL,
    membro_id INT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE NULL,
    PRIMARY KEY (id),
    INDEX idx_emprestimo_livro_ativo (livro_id, data_fim),
    INDEX idx_emprestimo_membro (membro_id),
    CONSTRAINT fk_emprestimo_livro
      FOREIGN KEY (livro_id) REFERENCES livro(id)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_emprestimo_membro
      FOREIGN KEY (membro_id) REFERENCES membro(id)
      ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Exemplos opcionais para teste manual. Remova os comentários para inserir:
-- INSERT INTO livro (titulo, autor, ano, isbn)
-- VALUES ('Dom Casmurro', 'Machado de Assis', 1899, '978-85-359-0277-5');
-- INSERT INTO membro (nome, matricula, contato)
-- VALUES ('Ana Souza', 'MAT-001', 'ana@email.com');

-- Consulta que apresenta empréstimos com os títulos e nomes relacionados:
-- SELECT e.id, l.titulo, m.nome, e.data_inicio, e.data_fim
-- FROM emprestimo e
-- JOIN livro l ON l.id = e.livro_id
-- JOIN membro m ON m.id = e.membro_id
-- ORDER BY e.id DESC;
