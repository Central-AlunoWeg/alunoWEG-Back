# alunoWEG-Back

API REST da Central AlunoWEG: Java 21, Spring Boot 4, MySQL 8.4, Flyway e Docker.

## Rodar com Docker

Pré-requisito: Docker Desktop.

```bash
cp .env.example .env
docker compose up --build
```

- Frontend: http://localhost:3001
- API no Docker: http://localhost:6767
- Saúde: http://localhost:6767/actuator/health
- MySQL: localhost:3307 (usuário e senha do `.env`)

Parar: `docker compose down`. Apagar também o banco: `docker compose down -v`.

## Rodar fora do Docker (IntelliJ)

Suba o banco com `docker compose up -d db` e rode `AlunoWegApplication`.
O Spring carrega as variáveis do `.env` automaticamente quando iniciado pela IDE.

## Estrutura de pastas

```
src/main/java/br/senai/alunoweg/
├── config/       configurações (CORS, segurança)
├── controller/   endpoints REST em /api/v1/...
├── service/      regras de negócio
├── repository/   acesso ao banco (Spring Data JPA)
├── entity/       entidades JPA
├── dto/          objetos de entrada e saída da API
├── mapper/       conversão entre entidades e DTOs
├── exception/    padrão único de erro e handler global
└── enums/        valores enumerados do domínio
src/main/resources/
└── db/migration/ migrations Flyway: V1__descricao.sql, V2__...
```

Essa é a estrutura adotada pelo projeto; novas camadas devem seguir essa organização.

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

PRs para `develop` e `main` precisam de título no padrão Conventional Commits, em português:
`tipo: descrição` ou `tipo(escopo): descrição`. Tipos: `feat`, `fix`, `chore`, `docs`, `refactor`, `test`.
Ex.: `feat: adiciona endpoint de login`, `chore(docker): configura nome do projeto`.
O CI (check "Título do PR") bloqueia o merge se o título estiver fora do padrão.

## Banco de dados

Mudança de schema **só** por nova migration (nunca editar uma já aplicada) e avisada no PR.

Usuário administrador de desenvolvimento: veja `V2__carga_administrador.sql`.
