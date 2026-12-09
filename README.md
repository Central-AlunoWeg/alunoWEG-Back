# alunoWEG-Back

API REST da Central AlunoWEG: Java 21, Spring Boot 4, Spring Data JPA (Hibernate), MySQL 8.4 e Docker.

Persistência via JPA: entidades em `model/`, repositórios `JpaRepository` em `repository/`.
As tabelas são criadas pelo Hibernate a partir das entidades (`ddl-auto: update`).

## Rodar com Docker

Pré-requisito: Docker Desktop.

```bash
cp .env.example .env
docker compose up --build
```

- API: http://localhost:8081
- Saúde: http://localhost:8081/actuator/health
- MySQL: localhost:3307 (usuário e senha do `.env`)

Parar: `docker compose down`. Apagar também o banco: `docker compose down -v`.

## Rodar fora do Docker (IntelliJ)

Suba só o banco com `docker compose up db` e rode `AlunoWegApplication`.
As variáveis têm padrão para `localhost` em `application.yml`; defina `JWT_SECRET` na configuração de execução.

## Estrutura de pastas

```
src/main/java/br/senai/alunoweg/
├── config/       configurações (CORS, segurança)
├── controller/   endpoints REST em /api/v1/...
├── service/      regras de negócio
├── repository/   acesso ao banco (Spring Data JPA)
├── model/        entidades JPA
├── dto/          objetos de entrada e saída da API
└── exception/    padrão único de erro e handler global
```

As pastas são criadas conforme a primeira classe de cada camada chega.

## Padrão de erro da API

Todo erro responde neste formato:

```json
{ "codigo": "VALIDACAO", "mensagem": "Dados inválidos.", "campos": [{ "campo": "descricao", "mensagem": "não deve estar em branco" }] }
```

Regras de negócio lançam `ResponseStatusException` (ex.: `409` em transição inválida); o `GlobalExceptionHandler` converte.

## Padrão de branches

- `main`: sempre estável; só recebe código por Pull Request com CI verde.
- `feature/<nº-issue>-descricao-curta`: ex. `feature/3-login`
- `fix/<nº-issue>-descricao-curta`: correção de bug

Commits em português, no imperativo: `Adiciona endpoint de login`.

## Banco de dados

O schema nasce das entidades JPA. Mudou uma entidade (tabela, coluna, relacionamento)? Avise no PR.

`update` só **adiciona** tabelas e colunas. Renomeou ou removeu um campo? A coluna antiga continua no banco:
rode `docker compose down -v` para recriar o banco do zero (apaga os dados locais).
