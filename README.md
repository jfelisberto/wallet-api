# Wallet API

API REST desenvolvida em **Java 21** e **Spring Boot 4** para gestão de contas, usuários e operações financeiras, utilizando **Oracle Database** (via Docker), **Spring Data JPA / Hibernate**, **Flyway** para versionamento de schema e **JPA Auditing** para rastreabilidade.

## Stack e Arquitetura

* **Linguagem e Runtime:** Java 21 (LTS)
* **Framework:** Spring Boot 4 (Web MVC, Data JPA, Validation, Flyway)
* **Persistência:** Hibernate ORM + Driver JDBC Oracle (`ojdbc11`) + `flyway-database-oracle`
* **Banco de Dados:** Oracle Database (Oracle Free 23ai via Docker)
* **Boas Práticas Aplicadas:**
  * Arquitetura em camadas (`domain`, `application`, `infrastructure`)
  * `BaseEntity` (`@MappedSuperclass`) para padronização de identidade (`UUID`), versionamento otimista (`@Version`) e auditoria (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`)
  * Soft delete com `@SoftDelete` (`deleted_at`) e índice único funcional para registros ativos no Oracle
  * Tratamento global de exceções com `@RestControllerAdvice` e `ProblemDetail` (RFC 7807)
  * DTOs imutáveis com Java `record` e Bean Validation (`@Valid`)

## Pré-requisitos

* **JDK 21** (`java -version` e `javac -version` configurados para Java 21)
* **Maven Wrapper (`./mvnw`)** incluído no repositório
* **Docker e Docker Compose** para executar a instância do Oracle Database

## Como Executar Localmente

### 1. Subir o Oracle Database via Docker

No diretório do seu ambiente Docker de bancos, inicie o container Oracle:

```bash
docker compose --profile oracle up -d
```

Aguarde a inicialização do serviço na porta `1521` com o service name `FREEPDB1`.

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
DB_USERNAME=erp
DB_PASSWORD=sua_senha_aqui
```

### 3. Executar a Aplicação

Na raiz do projeto, inicie o servidor:

```bash
./mvnw spring-boot:run
```

O **Flyway** executará as migrations de `src/main/resources/db/migration`, o **Hibernate** validará o schema (`ddl-auto: validate`) e a API responderá em `http://localhost:8080`.

## Endpoints Disponíveis

### Contas (`/api/accounts`)

* `POST /api/accounts` — Cria uma nova conta
* `GET /api/accounts` — Lista contas ativas
* `GET /api/accounts/{id}` — Consulta uma conta por ID
* `DELETE /api/accounts/{id}` — Executa exclusão lógica (`deleted_at`) da conta

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "holderName": "Jeferson Felisberto",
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

### Transferências (`/api/transfers`)

* `POST /api/transfers` — Executa transferência transacional entre contas com validação de saldo

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "sourceAccountId": "UUID_CONTA_ORIGEM",
    "targetAccountId": "UUID_CONTA_DESTINO",
    "amount": 250.00
  }'
```

## Roadmap de Evolução

* Hash de senhas com `PasswordEncoder` (BCrypt)
* Autenticação e autorização com Spring Security + JWT
* Integração do `AuditorAware<UUID>` com o contexto de segurança para preenchimento automático de `created_by` e `updated_by`
* Testes unitários e de integração com JUnit 5 e Mockito

## Licença

Este projeto está sob a licença Apache-2.0.
