-- MIGRAÇÃO ÚNICA para quem já possui o banco da primeira entrega (3.3).
-- Faça backup antes. Execute cada ALTER somente uma vez em biblioteca.
USE biblioteca;

ALTER TABLE livro
    ADD COLUMN quantidade_total INT NOT NULL DEFAULT 1,
    ADD COLUMN quantidade_disponivel INT NOT NULL DEFAULT 1;

ALTER TABLE emprestimo
    ADD COLUMN data_prevista DATE NULL AFTER data_inicio,
    ADD COLUMN situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO' AFTER data_fim;

-- Converte os empréstimos existentes: previsão padrão de 14 dias.
UPDATE emprestimo
SET data_prevista = DATE_ADD(data_inicio, INTERVAL 14 DAY)
WHERE data_prevista IS NULL;

UPDATE emprestimo
SET situacao = CASE WHEN data_fim IS NULL THEN 'ATIVO' ELSE 'FINALIZADO' END;

-- Recalcula exemplares disponíveis, considerando a quantidade emprestada atualmente.
UPDATE livro l
SET l.quantidade_disponivel = GREATEST(0, l.quantidade_total - (
    SELECT COUNT(*) FROM emprestimo e
    WHERE e.livro_id = l.id AND e.situacao = 'ATIVO'
));

ALTER TABLE emprestimo MODIFY data_prevista DATE NOT NULL;
CREATE INDEX idx_emprestimo_livro_situacao ON emprestimo(livro_id, situacao);

-- Depois da migração, valide com SELECT * FROM livro e SELECT * FROM emprestimo.
