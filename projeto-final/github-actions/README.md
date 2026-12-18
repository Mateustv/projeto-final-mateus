# GitHub Actions – CI/CD Java (Aula 5 e Projeto Final)

Workflow: [ci-cd.yml](ci-cd.yml) – testes JUnit com Maven → build da imagem → smoke test em `/actuator/health` → push para o Docker Hub (só na `main`).

## Como usar no seu repositório

1. Copie `ci-cd.yml` para `.github/workflows/ci-cd.yml` na raiz do repositório.
2. No GitHub: **Settings > Secrets and variables > Actions**
   - `DOCKERHUB_USER` = seu usuário do Docker Hub
   - `DOCKERHUB_TOKEN` = Access Token criado em Docker Hub > Account settings > Personal access tokens
3. Faça um push na `main` e acompanhe a aba **Actions**.
4. **Settings > Branches**: exija o check `build-test-push` verde antes do merge.

O projeto de referência é o `hello-spring` (pasta [aula-02-servidores/exemplos/aula02-hello-spring](../../aula-02-servidores/exemplos/aula02-hello-spring)).
