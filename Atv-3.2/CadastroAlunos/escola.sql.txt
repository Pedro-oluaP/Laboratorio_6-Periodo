-- Banco de dados e tabelas do projeto CadastroAlunos
-- Execute este script no MySQL Workbench ou no cliente MySQL.

CREATE DATABASE IF NOT EXISTS escola
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE escola;

CREATE TABLE IF NOT EXISTS aluno (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS professor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    disciplina VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS curso (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    carga_horaria INT NOT NULL
);
