# MovieFlix Mateus Tavares D. de Araújo

Projeto final da disciplina, baseado em Spring Boot, Docker, Nginx, PostgreSQL, CI/CD e arquitetura de dados.

## Arquitetura

```
                 ┌──────────── Docker Compose ─────────────┐
 Navegador ──►   │ Nginx (proxy reverso, :8080→80)         │
 (DNS opcional)  │   └──► Spring Boot (app:8080)           │
                 │          └──► PostgreSQL (db:5432)       │
                 │                 ├─ public: filme, avaliacao (aplicação)
                 │                 └─ dw: tabelas + views mart_* (analytics)
                 └──────────────────────▲──────────────────┘
 data-lake/*.csv ── ETL (psql \copy) ───┘

 GitHub Actions: mvn verify → docker build → Postgres + ETL → smoke test → push Docker Hub
```

O Nginx recebe as requisições e encaminha para o Spring Boot, resolvendo o nome `app` pelo DNS interno do Docker. A aplicação grava filmes e avaliações no PostgreSQL. A parte analítica fica isolada no schema `dw`: os CSVs brutos do Data Lake são carregados no DW, e as views `mart_*` formam o Data Mart.

Decisões:

- O Dockerfile é multi-stage: o Maven compila e a imagem final leva só a JRE, rodando com usuário não-root.
- O smoke test do CI sobe um PostgreSQL real, porque a aplicação não inicia sem banco, e executa o ETL completo. Assim o SQL também é validado a cada push.
- LGPD: os dados são fictícios. Em produção, os usuários seriam pseudonimizados no DW: o nome não é necessário para as análises, que usam só idade e país.

## Executar localmente

```powershell
docker compose up -d --build
```

Aplicação via proxy: http://localhost:8080

Endpoints:

- `GET /filmes` e `POST /filmes` (titulo, genero, ano)
- `POST /filmes/{id}/avaliacoes` (usuario, nota de 1 a 5)
- `GET /filmes/{id}/avaliacoes` (lista e média)
- `GET /actuator/health`

Exemplo:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/filmes `
  -ContentType "application/json" `
  -Body '{"titulo":"Central do Brasil","genero":"Drama","ano":1998}'
```


## Dados: Data Lake → DW → Data Mart

- **Data Lake:** `data-lake/` (`movies.csv`, `users.csv`, `ratings.csv`, dados fictícios).
- **DW:** schema `dw` no PostgreSQL (`sql/01-dw.sql`), com chaves e checks de qualidade.
- **ETL:** `sql/02-etl.sql` (`\copy` CSV → tabelas).
- **Data Mart:** views `dw.mart_*` (`sql/03-datamart.sql`): top 10 por gênero, nota por faixa etária, avaliações por país.
- **Consultas:** `sql/04-consultas.sql`.

Rodar tudo (com a stack no ar):

```powershell
docker compose --profile etl run --rm etl
```

## CI/CD

`.github/workflows/ci-cd.yml`: `mvn verify` → build da imagem → PostgreSQL + ETL → smoke test em `/actuator/health` → push no Docker Hub (só na `main`). O GitHub só executa workflows em `.github/workflows` na **raiz** do repositório, então este diretório deve ser a raiz do repositório de entrega. Configure os secrets `DOCKERHUB_USER` e `DOCKERHUB_TOKEN`.

## Pendente (depende de você)

- Criar o repositório e os secrets no GitHub/Docker Hub.
- Domínio/DNS opcional (ex.: DuckDNS) apontando para o Nginx.
- Diagrama visual (opcional; o README já tem um em texto) e prints da demonstração.
- Opcional: enriquecer `movies.csv` com dados da OMDb API (requer chave gratuita).
