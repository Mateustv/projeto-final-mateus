-- Data Mart: visões de negócio a partir do DW

CREATE VIEW dw.mart_top10_por_genero AS
SELECT genero, titulo, media, total_avaliacoes, posicao
FROM (
    SELECT m.genero, m.titulo,
           ROUND(AVG(r.nota), 2) AS media,
           COUNT(*)              AS total_avaliacoes,
           ROW_NUMBER() OVER (PARTITION BY m.genero ORDER BY AVG(r.nota) DESC, COUNT(*) DESC) AS posicao
    FROM dw.movies m
    JOIN dw.ratings r ON r.movie_id = m.id
    GROUP BY m.genero, m.titulo
) t
WHERE posicao <= 10;

CREATE VIEW dw.mart_nota_por_faixa_etaria AS
SELECT CASE
           WHEN u.idade < 18 THEN '< 18'
           WHEN u.idade < 30 THEN '18-29'
           WHEN u.idade < 45 THEN '30-44'
           ELSE '45+'
       END AS faixa_etaria,
       ROUND(AVG(r.nota), 2) AS media,
       COUNT(*)              AS total_avaliacoes
FROM dw.ratings r
JOIN dw.users u ON u.id = r.user_id
GROUP BY 1
ORDER BY 1;

CREATE VIEW dw.mart_avaliacoes_por_pais AS
SELECT u.pais, COUNT(*) AS total_avaliacoes
FROM dw.ratings r
JOIN dw.users u ON u.id = r.user_id
GROUP BY u.pais
ORDER BY total_avaliacoes DESC;
