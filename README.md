# Wallet API

API REST desenvolvida em **Java 21** e **Spring Boot 4** para gestão de contas, usuários e autenticação, utilizando **Oracle Database** (via Docker), **Redis** para revogação de tokens JWT, **Spring Data JPA / Hibernate**, **Flyway** para versionamento de schema e **JPA Auditing** para rastreabilidade.

## Stack e Arquitetura

* **Linguagem e Runtime:** Java 21 (LTS)
* **Framework:** Spring Boot 4 (Web MVC, Security, Data JPA, Data Redis, Validation, Flyway)
* **Segurança:** Argon2id (`PasswordEncoder` com Bouncy Castle), JWT (JJWT) e revogação/blacklist no Redis com TTL
* **Persistência:** Hibernate ORM + Driver JDBC Oracle (`ojdbc11`) + `flyway-database-oracle`
* **Banco de Dados:** Oracle Database (Oracle Free 23ai via Docker) e Redis (instância local)
* **Documentação:** OpenAPI 3 / Swagger UI (`springdoc-openapi`)
* **Boas Práticas Aplicadas:**
  * Arquitetura em camadas (`domain`, `application`, `infrastructure`)
  * `BaseEntity` (`@MappedSuperclass`) para padronização de identidade (`UUID`), versionamento otimista (`@Version`) e auditoria (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`)
  * Soft delete com `@SoftDelete` (`deleted_at`) e índice único funcional para registros ativos no Oracle
  * Tratamento global de exceções com `@RestControllerAdvice` e `ProblemDetail` (RFC 7807)
  * DTOs imutáveis com Java `record` e Bean Validation (`@Valid`), incluindo validação cruzada de confirmação de senha[cite: 29, 30]

## Pré-requisitos

* **JDK 21** (`java -version` e `javac -version` configurados para Java 21)
* **Maven Wrapper (`./mvnw`)** incluído no repositório
* **Docker e Docker Compose** para executar a instância do Oracle Database
* **Redis** em execução local (porta padrão `6379`)[cite: 29, 30]

## Como Executar Localmente

### 1. Subir o Oracle Database via Docker

O repositório inclui um `docker-compose.yml` de referência com o serviço `oracle-db` (`gvenzl/oracle-free:23-slim`, container `db-oracle`, porta `1521`, volume `oracle_data` e `healthcheck` integrado).
No docker-compose.yml de exemplo, `ORACLE_PASSWORD` define a senha do administrador e `APP_USER` / `APP_USER_PASSWORD` correspondem às credenciais usadas em `DB_USERNAME` e `DB_PASSWORD`no `.env`.
Como ele usa os profiles `oracle` e `all`, suba com:

```bash
docker compose --profile oracle up -d
```

Aguarde a inicialização do serviço na porta `1521` com o service name `FREEPDB1`.
Para acompanhar o healthcheck até ficar healthy (service name FREEPDB1):
```bash
docker compose ps
```

### 2. Configurar Variáveis de Ambiente

Na raiz do projeto, copie o arquivo de exemplo e preencha suas credenciais locais:

```bash
cp .env.example .env
```

Conteúdo do `.env`:

```env
DB_CONNECTION=oracle
DB_PORT=1521
DB_HOST=localhost
DB_SERVICE=FREEPDB1
DB_USERNAME=seu_usuario_banco
DB_PASSWORD=sua_senha_aqui
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
JWT_SECRET=chave-secreta-local-com-pelo-menos-32-bytes
JWT_EXPIRATION_SECONDS=3600
```

### 3. Executar a Aplicação

Na raiz do projeto, inicie o servidor:

```bash
./mvnw spring-boot:run
```

O **Flyway** executará as migrations de `src/main/resources/db/migration`, o **Hibernate** validará o schema (`ddl-auto: validate`) e a API responderá em `http://localhost:8080`.

## Documentação Interativa (Swagger / OpenAPI)
* Swagger UI: http://localhost:8080/swagger-ui.html (ou http://localhost:8080/swagger-ui/index.html)
* Especificação OpenAPI (JSON): http://localhost:8080/v3/api-docs
* Como autenticar na interface: faça POST /api/auth/login para obter o accessToken, clique em Authorize, informe apenas o token (sem prefixo Bearer ) e execute as rotas protegidas.

## Endpoints Disponíveis
As rotas sob /api/** (exceto o fluxo de login, conforme configurado no SecurityConfig) esperam o cabeçalho Authorization: Bearer <token>.

### Autenticação (`/api/auth`)

* `POST /api/auth/login` — Autentica o usuário (validando a senha com Argon2) e retorna o JWT
* `POST /api/auth/logout` — Revoga o token atual no Redis (wallet:auth:revoked:jti:<jti>) com TTL até a expiração
* `POST /api/auth/logout-all` — Invalida sessões anteriores do usuário no Redis (wallet:auth:valid_after:user:<userId>) e revoga o token atual

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@email.com",
    "password": "password123"
  }'
```
### Contas (`/api/accounts`)

* `POST /api/accounts` — Cria uma nova conta
* `GET /api/accounts` — Lista contas ativas
* `GET /api/accounts/{id}` — Consulta uma conta por ID
* `DELETE /api/accounts/{id}` — Executa exclusão lógica (`deleted_at`) da conta

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "holderName": "Juliano Felisberto",
    "document": "12345678900",
    "initialBalance": 1500.50
  }'
```

### Usuários (`/api/users`)

* `POST /api/users` — Cadastra um novo usuário
* `GET /api/users` — Lista usuários ativos

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Juliano Felisberto",
    "email": "julianoeloi1@gmail.com",
    "password": "password123",
    "avatar": "[https://example.com/avatar.png](https://example.com/avatar.png)"
  }'
```

## Roadmap de Evolução

* Implementação do fluxo transacional de transferências (POST /api/transfers) com validação de saldo e concorrência
* Revisão de políticas de acesso em SecurityConfig (ex.: cadastro público controlado vs. rotas autenticadas) e tratamento de indisponibilidade do Redis
* Refresh token / gestão de sessão para integração com interface web
* Testes unitários e de integração com JUnit 5 e Mockito

## Licença

Este projeto está sob a licença Apache-2.0.
