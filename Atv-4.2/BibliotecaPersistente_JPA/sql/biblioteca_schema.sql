-- Esquema completo da versão 2 - executar para criar um banco novo.
CREATE DATABASE IF NOT EXISTS biblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca;

CREATE TABLE IF NOT EXISTS livro (
    id INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(200) NULL,
    ano INT NULL,
    isbn VARCHAR(50) NULL,
    quantidade_total INT NOT NULL DEFAULT 1,
    quantidade_disponivel INT NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT chk_livro_quantidades CHECK (quantidade_total >= 1 AND quantidade_disponivel >= 0 AND quantidade_disponivel <= quantidade_total)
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
    data_prevista DATE NOT NULL,
    data_fim DATE NULL,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    INDEX idx_emprestimo_livro_situacao (livro_id, situacao),
    INDEX idx_emprestimo_membro (membro_id),
    CONSTRAINT chk_emprestimo_situacao CHECK (situacao IN ('ATIVO','FINALIZADO')),
    CONSTRAINT fk_emprestimo_livro FOREIGN KEY (livro_id) REFERENCES livro(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_emprestimo_membro FOREIGN KEY (membro_id) REFERENCES membro(id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Observação: Usuario é o nome da entidade Java; ela reutiliza a tabela membro.
