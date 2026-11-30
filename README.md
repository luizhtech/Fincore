# FinCore 💰

API REST para gerenciamento financeiro pessoal, desenvolvida com Java e Spring Boot.

O FinCore é um projeto desenvolvido com o objetivo de praticar conceitos de desenvolvimento Back-end, construção de APIs REST, persistência de dados e organização de código.

## 🚀 Tecnologias

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Bean Validation

## 📌 Funcionalidades

- [x] Listar transações
- [x] Cadastrar transações
- [x] Atualizar transações
- [x] Excluir transações
- [x] Separar receitas e despesas com Enum
- [x] Utilizar DTOs para entrada e saída de dados
- [x] Validar dados recebidos pela API
- [x] Tratar erros de validação

## 🏗️ Estrutura do projeto

```text
src/main/java/com/fincore/
├── controller/
├── dto/
├── entity/
├── enums/
├── exception/
├── repository/
└── service/
```

## ⚙️ Como executar

### Pré-requisitos

- Java instalado
- PostgreSQL instalado
- Git

### 1. Clone o repositório

```bash
git clone https://github.com/luizhtech/Fincore.git
cd Fincore
```

### 2. Crie o banco de dados

No PostgreSQL, crie um banco chamado `fincore`.

### 3. Configure a senha

Defina a variável de ambiente `DB_PASSWORD` com a senha do seu PostgreSQL.

No Git Bash:

```bash
export DB_PASSWORD="sua_senha"
```

### 4. Execute a aplicação

No Git Bash:

```bash
./mvnw spring-boot:run
```

No Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação será iniciada localmente.

## 🔗 Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/transactions` | Lista transações |
| POST | `/api/transactions` | Cadastra transação |
| PUT | `/api/transactions/{id}` | Atualiza transação |
| DELETE | `/api/transactions/{id}` | Exclui transação |

## 📚 Objetivo

O FinCore é um projeto em evolução, desenvolvido como parte dos meus estudos em Java e desenvolvimento Back-end.

Novas funcionalidades e melhorias serão adicionadas ao longo do desenvolvimento.
