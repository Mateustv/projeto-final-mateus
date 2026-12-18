-- ETL: Data Lake (CSV) -> Data Warehouse (PostgreSQL)
-- Executado pelo serviço "etl" do compose.yaml (psql), com data-lake montado em /data-lake
\copy dw.movies  FROM '/data-lake/movies.csv'  WITH (FORMAT csv, HEADER true)
\copy dw.users   FROM '/data-lake/users.csv'   WITH (FORMAT csv, HEADER true)
\copy dw.ratings FROM '/data-lake/ratings.csv' WITH (FORMAT csv, HEADER true)
