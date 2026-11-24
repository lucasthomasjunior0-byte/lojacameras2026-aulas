-- Banco de desenvolvimento: lojacameras2026_dev
-- Usuario: lojacameras_app
-- Rode no pgAdmin depois dos POSTs do Postman.

SELECT id, nome, status
FROM categoria_camera
ORDER BY id;

SELECT id, razao_social, cnpj, status
FROM fornecedor
ORDER BY id;

SELECT
    c.id,
    c.sku,
    c.descricao,
    c.saldo_estoque,
    c.valor_unitario,
    c.estoque_minimo,
    (c.saldo_estoque * c.valor_unitario) AS valor_estoque,
    c.data_cadastro,
    c.status,
    cat.nome AS categoria,
    f.razao_social AS fornecedor
FROM camera c
JOIN categoria_camera cat ON cat.id = c.categoria_camera_id
LEFT JOIN fornecedor f ON f.id = c.fornecedor_id
ORDER BY c.id;
