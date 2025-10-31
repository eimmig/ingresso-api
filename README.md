# 🎫 Sistema de Gestão de Ingressos - API REST

API REST completa para gerenciamento de eventos, vendas de ingressos e relatórios, desenvolvida com Spring Boot 3.5.6 e Java 17.

## 📋 Índice

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Executando a Aplicação](#executando-a-aplicação)
- [Endpoints da API](#endpoints-da-api)
- [Testes](#testes)
- [Estrutura do Projeto](#estrutura-do-projeto)

## ✨ Funcionalidades

### 1. Gestão de Usuários
- Cadastro, atualização e exclusão de usuários
- Login e autenticação
- Perfis: CUSTOMER, ADMIN, ORGANIZER

### 2. Gestão de Eventos
- Criação e gerenciamento de eventos
- Consulta de eventos disponíveis
- Controle de status (ACTIVE, CANCELLED, COMPLETED, SOLD_OUT)
- Gerenciamento de ingressos disponíveis

### 3. Venda de Ingressos
- Compra de ingressos
- Validação e uso de ingressos
- Cancelamento e reembolso
- Código único para cada ingresso

### 4. Geração de Relatórios
- Relatórios de vendas por evento
- Relatórios diários, semanais e mensais
- Análise de receita total

## 🛠 Tecnologias

- **Java 17**
- **Spring Boot 3.5.6**
  - Spring Web
  - Spring Data JPA
  - Spring Validation
- **PostgreSQL 16.x** (Produção)
- **H2 Database** (Testes)
- **Lombok**
- **JUnit 5 & Mockito** (Testes Unitários)
- **Pitest** (Testes de Mutação)
- **JaCoCo** (Cobertura de Código)
- **Maven**

## 📦 Pré-requisitos

- Java 17 ou superior
- Maven 3.6+
- PostgreSQL 16.x
- Git

## ⚙️ Configuração

### 1. Clone o repositório

```bash
git clone <repository-url>
cd ingressoapi
```

### 2. Configure o PostgreSQL

Crie o banco de dados:

```sql
CREATE DATABASE ingresso_db;
```

### 3. Configure as credenciais do banco

Edite `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ingresso_db
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
```

## 🚀 Executando a Aplicação

### Compilar o projeto

```bash
mvn clean install
```

### Executar a aplicação

```bash
mvn spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

## 📡 Endpoints da API

### 👤 Usuários (`/api/users`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/users` | Criar novo usuário |
| GET | `/api/users/{id}` | Buscar usuário por ID |
| GET | `/api/users/email/{email}` | Buscar usuário por email |
| GET | `/api/users` | Listar todos usuários |
| PUT | `/api/users/{id}` | Atualizar usuário |
| DELETE | `/api/users/{id}` | Deletar usuário |
| POST | `/api/users/login` | Login de usuário |

**Exemplo de requisição - Criar usuário:**

```json
POST /api/users
{
  "name": "João Silva",
  "email": "joao@email.com",
  "password": "senha123",
  "role": "CUSTOMER"
}
```

### 🎉 Eventos (`/api/events`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/events?organizerId={id}` | Criar novo evento |
| GET | `/api/events/{id}` | Buscar evento por ID |
| GET | `/api/events` | Listar todos eventos |
| GET | `/api/events/available` | Listar eventos disponíveis |
| GET | `/api/events/organizer/{id}` | Eventos de um organizador |
| GET | `/api/events/date-range` | Eventos por período |
| PUT | `/api/events/{id}` | Atualizar evento |
| PATCH | `/api/events/{id}/cancel` | Cancelar evento |
| DELETE | `/api/events/{id}` | Deletar evento |

**Exemplo de requisição - Criar evento:**

```json
POST /api/events?organizerId=1
{
  "name": "Show Rock in Rio",
  "description": "Festival de música",
  "eventDate": "2025-12-31T20:00:00",
  "location": "Rio de Janeiro - RJ",
  "totalTickets": 1000,
  "price": 150.00
}
```

### 🎟️ Ingressos (`/api/tickets`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/tickets/purchase?eventId={id}&customerId={id}` | Comprar ingresso |
| GET | `/api/tickets/{id}` | Buscar ingresso por ID |
| GET | `/api/tickets/code/{code}` | Buscar por código |
| GET | `/api/tickets` | Listar todos ingressos |
| GET | `/api/tickets/customer/{id}` | Ingressos do cliente |
| GET | `/api/tickets/customer/{id}/active` | Ingressos ativos |
| GET | `/api/tickets/event/{id}` | Ingressos do evento |
| GET | `/api/tickets/event/{id}/count` | Contar vendidos |
| PATCH | `/api/tickets/use?ticketCode={code}` | Usar ingresso |
| PATCH | `/api/tickets/{id}/cancel` | Cancelar ingresso |
| PATCH | `/api/tickets/{id}/refund` | Reembolsar ingresso |
| DELETE | `/api/tickets/{id}` | Deletar ingresso |

**Exemplo de requisição - Comprar ingresso:**

```bash
POST /api/tickets/purchase?eventId=1&customerId=1
```

### 📊 Relatórios (`/api/reports`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/reports/event/{id}` | Relatório de evento |
| POST | `/api/reports/daily` | Relatório diário |
| POST | `/api/reports/weekly` | Relatório semanal |
| POST | `/api/reports/monthly` | Relatório mensal |
| POST | `/api/reports/period` | Relatório customizado |
| GET | `/api/reports/{id}` | Buscar relatório |
| GET | `/api/reports` | Listar relatórios |
| GET | `/api/reports/event/{id}` | Relatórios do evento |
| GET | `/api/reports/type/{type}` | Relatórios por tipo |
| DELETE | `/api/reports/{id}` | Deletar relatório |

## 🧪 Testes

### Executar todos os testes

```bash
mvn test
```

### Executar testes com cobertura (JaCoCo)

```bash
mvn clean test jacoco:report
```

Relatório disponível em: `target/site/jacoco/index.html`

### Executar testes de mutação (Pitest)

```bash
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Relatório disponível em: `target/pit-reports/index.html`

### Critérios de Qualidade

- **Cobertura de Código:** ≥ 85% (JaCoCo)
- **Índice de Mutação:** ≥ 80% (Pitest)
- **Testes Unitários:** Todos os métodos de serviço
- **Testes de Integração:** Fluxos principais
- **Testes End-to-End:** Casos de uso críticos

## 📁 Estrutura do Projeto

```
ingressoapi/
├── src/
│   ├── main/
│   │   ├── java/com/ingressoapi/
│   │   │   ├── controller/        # REST Controllers
│   │   │   │   ├── UserController.java
│   │   │   │   ├── EventController.java
│   │   │   │   ├── TicketController.java
│   │   │   │   └── ReportController.java
│   │   │   ├── service/           # Business Logic
│   │   │   │   ├── UserService.java
│   │   │   │   ├── EventService.java
│   │   │   │   ├── TicketService.java
│   │   │   │   └── ReportService.java
│   │   │   ├── model/             # JPA Entities
│   │   │   │   ├── User.java
│   │   │   │   ├── Event.java
│   │   │   │   ├── Ticket.java
│   │   │   │   └── SalesReport.java
│   │   │   ├── repository/        # Data Access
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── EventRepository.java
│   │   │   │   ├── TicketRepository.java
│   │   │   │   └── SalesReportRepository.java
│   │   │   ├── exception/         # Exception Handling
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── IngressoapiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/ingressoapi/  # Test Classes
│       └── resources/
│           └── application.properties
├── pom.xml
└── README.md
```

## 🔒 Regras de Negócio

### Eventos
- Data do evento deve ser no futuro
- Ingressos disponíveis não podem ser negativos
- Status muda automaticamente para SOLD_OUT quando esgotado
- Eventos completados não podem ser cancelados

### Ingressos
- Apenas eventos ACTIVE podem vender ingressos
- Código único gerado automaticamente (formato: TKT-XXXXXXXX)
- Ingressos usados não podem ser reembolsados
- Cancelamento/reembolso devolve ingresso ao pool disponível

### Usuários
- Email deve ser único
- Senha mínima de 6 caracteres
- Três perfis: CUSTOMER, ADMIN, ORGANIZER

## 📝 Notas de Desenvolvimento

- Todas as entidades possuem timestamps automáticos (createdAt, updatedAt)
- Validação Bean Validation em todos os endpoints
- Tratamento global de exceções
- Transações gerenciadas pelo Spring
- Lazy loading para relacionamentos

## 🤝 Contribuindo

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais como parte do curso de Engenharia de Software da UTFPR.

## 👥 Autores

Desenvolvido conforme especificações do Plano de Teste do Sistema de Gestão de Ingressos.

---

⭐ **Plano de Teste Completo:** Veja `.github/instructions.md` para detalhes sobre estratégia de testes
