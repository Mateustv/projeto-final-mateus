-- Data Warehouse: dados tratados, em schema próprio (separado das tabelas da aplicação)
CREATE SCHEMA IF NOT EXISTS dw;

-- CASCADE também remove as views do Data Mart, que dependem destas tabelas
DROP TABLE IF EXISTS dw.ratings, dw.users, dw.movies CASCADE;

CREATE TABLE dw.movies (
    id     INT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    genero VARCHAR(50)  NOT NULL,
    ano    INT
);

CREATE TABLE dw.users (
    id    INT PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL,
    idade INT CHECK (idade > 0),
    pais  VARCHAR(60)  NOT NULL
);

CREATE TABLE dw.ratings (
    user_id  INT NOT NULL REFERENCES dw.users(id),
    movie_id INT NOT NULL REFERENCES dw.movies(id),
    nota     INT NOT NULL CHECK (nota BETWEEN 1 AND 5),
    PRIMARY KEY (user_id, movie_id)
);
