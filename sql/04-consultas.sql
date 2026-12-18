-- Consultas analíticas

-- 1. Os 5 filmes mais populares (mais avaliações)
SELECT m.titulo, COUNT(*) AS avaliacoes
FROM dw.ratings r JOIN dw.movies m ON m.id = r.movie_id
GROUP BY m.titulo
ORDER BY avaliacoes DESC, m.titulo
LIMIT 5;

-- 2. Gênero com a melhor avaliação média
SELECT m.genero, ROUND(AVG(r.nota), 2) AS media
FROM dw.ratings r JOIN dw.movies m ON m.id = r.movie_id
GROUP BY m.genero
ORDER BY media DESC
LIMIT 1;

-- 3. País que mais assiste filmes (proxy: mais avaliações)
SELECT pais, total_avaliacoes
FROM dw.mart_avaliacoes_por_pais
LIMIT 1;

-- Data Mart
SELECT * FROM dw.mart_top10_por_genero ORDER BY genero, posicao;
SELECT * FROM dw.mart_nota_por_faixa_etaria;
SELECT * FROM dw.mart_avaliacoes_por_pais;
