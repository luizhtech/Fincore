# FinCore 💰

![CI](https://github.com/luizhtech/Fincore/actions/workflows/ci.yml/badge.svg)

API REST para gerenciamento financeiro pessoal, desenvolvida com Java e Spring Boot.

Permite registrar receitas e despesas, filtrar transações por tipo, valor e período, e consultar um resumo com o saldo atual.

## 🚀 Tecnologias

- Java 25
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- PostgreSQL
- JUnit 5, Mockito e MockMvc (testes)
- H2 (banco em memória para os testes)
- Docker Compose
- GitHub Actions (CI)

## 📌 Funcionalidades

- CRUD completo de transações
- Separação entre receitas (`INCOME`) e despesas (`EXPENSE`)
- Filtros combináveis por tipo, valor mínimo e período
- Resumo financeiro com total de receitas, total de despesas e saldo
- Validação dos dados de entrada com mensagens em português
- Respostas de erro padronizadas para validação, recurso não encontrado e requisições malformadas
- Testes automatizados rodando a cada push

## 🏗️ Arquitetura

```text
src/main/java/com/fincore/
├── controller/   # Endpoints REST: recebe a requisição e devolve a resposta
├── service/      # Regras de negócio
├── repository/   # Acesso ao banco (Spring Data JPA + Specifications para os filtros)
├── entity/       # Entidades JPA
├── dto/          # Records de entrada e saída da API
├── enums/        # Tipos de transação
└── exception/    # Exceções e tratamento global de erros
```

O fluxo segue `Controller → Service → Repository`. A API recebe e devolve DTOs e nunca expõe a entidade diretamente.

## 🔗 Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/transactions` | Lista transações (aceita filtros) |
| GET | `/api/transactions/{id}` | Busca uma transação por id |
| GET | `/api/transactions/summary` | Total de receitas, despesas e saldo |
| POST | `/api/transactions` | Cadastra uma transação |
| PUT | `/api/transactions/{id}` | Atualiza uma transação |
| DELETE | `/api/transactions/{id}` | Exclui uma transação |

### Filtros da listagem

Todos são opcionais e podem ser combinados:

| Parâmetro | Exemplo | Descrição |
|---|---|---|
| `type` | `INCOME` | Tipo da transação (`INCOME` ou `EXPENSE`) |
| `minAmount` | `100.00` | Valor mínimo |
| `startDate` | `2026-12-01` | Data inicial (inclusive) |
| `endDate` | `2026-12-31` | Data final (inclusive) |

```http
GET /api/transactions?type=EXPENSE&startDate=2026-12-01&endDate=2026-12-31
```

### Exemplos

**Cadastrar uma transação**

```http
POST /api/transactions
Content-Type: application/json

{
  "description": "Salário",
  "amount": 5000.00,
  "type": "INCOME",
  "date": "2026-12-05"
}
```

Resposta `201 Created`:

```json
{
  "id": 1,
  "description": "Salário",
  "amount": 5000.00,
  "type": "INCOME",
  "date": "2026-12-05"
}
```

**Resumo financeiro:** `GET /api/transactions/summary`

```json
{
  "totalIncome": 5000.00,
  "totalExpense": 1250.50,
  "balance": 3749.50
}
```

**Erro de validação:** `400 Bad Request`

```json
{
  "status": 400,
  "error": "Erro de validação",
  "messages": [
    "A descrição é obrigatória.",
    "O valor deve ser maior que zero."
  ],
  "timestamp": "2026-12-07T20:30:00"
}
```

## ⚙️ Como executar

### Pré-requisitos

- Java 25
- Docker (ou um PostgreSQL instalado localmente)

### 1. Clone o repositório

```bash
git clone https://github.com/luizhtech/Fincore.git
cd Fincore
```

### 2. Suba o banco de dados

```bash
docker compose up -d
```

Isso cria um PostgreSQL com o banco `fincore` (usuário `postgres`, senha `postgres`).

Se preferir usar um PostgreSQL próprio, crie o banco `fincore` e ajuste as variáveis do passo 3.

### 3. Configure as variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/fincore` | URL do banco |
| `DB_USERNAME` | `postgres` | Usuário |
| `DB_PASSWORD` | sem padrão | Senha (obrigatória) |

```bash
export DB_PASSWORD=postgres
```

No PowerShell: `$env:DB_PASSWORD="postgres"`

### 4. Execute a aplicação

```bash
./mvnw spring-boot:run
```

No Windows: `.\mvnw.cmd spring-boot:run`

A API fica disponível em `http://localhost:8080`.

## 🧪 Testes

```bash
./mvnw test
```

Os testes usam um banco H2 em memória, então não precisam de PostgreSQL. Eles cobrem:

- **Service:** regras de negócio com o repositório simulado via Mockito
- **Controller:** status HTTP, validação e formato das respostas de erro via MockMvc
- **Contexto:** verifica se a aplicação sobe corretamente

## 🛣️ Próximos passos

- Paginação na listagem
- Migrations de banco com Flyway
- Categorias de transação
- Documentação interativa com Swagger/OpenAPI
- Autenticação com Spring Security + JWT
