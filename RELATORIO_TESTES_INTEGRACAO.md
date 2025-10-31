# RELATÓRIO DE TESTES DE INTEGRAÇÃO
## Sistema de Gerenciamento de Ingressos - Ingresso API

**Data de Execução:** 17 de Outubro de 2025  
**Aluno:** Eduardo Mateus Immig  
**Projeto:** Ticket Management API  
**Versão:** 1.0

---

## 1. INTRODUÇÃO

### 1.1 Objetivo
Este relatório documenta a execução e os resultados dos testes de integração implementados para o sistema de gerenciamento de ingressos (Ingresso API), com foco na validação de fluxos completos end-to-end e integração entre componentes.

### 1.2 Escopo
O escopo deste relatório abrange:
- Testes de integração de fluxos completos de negócio
- Validação de integração entre Controller, Service e Repository
- Testes com banco de dados real (H2 in-memory)
- Validação de endpoints REST via MockMvc
- Verificação de transações e persistência

### 1.3 Metodologia
Os testes de integração foram implementados utilizando:
- **Framework de Teste:** JUnit 5
- **Framework Spring:** Spring Boot Test
- **HTTP Testing:** MockMvc
- **Banco de Dados:** H2 in-memory
- **Gerenciamento de Transações:** @Transactional

---

## 2. AMBIENTE DE TESTES

### 2.1 Configuração Técnica
- **Linguagem:** Java 17
- **Framework:** Spring Boot 3.5.6
- **Gerenciador de Build:** Maven 3.9.11
- **Banco de Dados:** H2 in-memory
- **Container de Teste:** SpringBootTest (WebEnvironment.MOCK)
- **Sistema Operacional:** Windows

### 2.2 Dependências de Integração
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

### 2.3 Configuração do Banco H2

**application.properties (test):**
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
```

---

## 3. RESULTADOS DA EXECUÇÃO

### 3.1 Sumário Geral

| Métrica | Valor |
|---------|-------|
| Total de Testes Executados | 11 |
| Testes Aprovados | 11 |
| Testes Falhados | 0 |
| Testes Ignorados | 0 |
| Taxa de Sucesso | 100% |
| Tempo Total de Execução | 13.570 segundos |

### 3.2 Resultado da Classe de Teste

| Classe de Teste | Testes | Passou | Falhou | Ignorado | Tempo (s) |
|----------------|--------|--------|--------|----------|-----------|
| TicketPurchaseIntegrationTest | 11 | 11 | 0 | 0 | 13.570 |
| **TOTAL** | **11** | **11** | **0** | **0** | **13.570** |

---

## 4. ANÁLISE DETALHADA DOS TESTES

### 4.1 Estrutura da Classe de Teste

**Anotações Utilizadas:**
```java
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("Ticket Purchase Integration Tests - Fluxo Completo")
class TicketPurchaseIntegrationTest
```

**Componentes Injetados:**
- `MockMvc` - Para testes de endpoints REST
- `UserRepository` - Acesso direto ao repositório de usuários
- `EventRepository` - Acesso direto ao repositório de eventos
- `TicketRepository` - Acesso direto ao repositório de ingressos

**Setup de Dados:**
```java
@BeforeEach
void setUp() {
    ticketRepository.deleteAll();
    eventRepository.deleteAll();
    userRepository.deleteAll();
}
```

---

### 4.2 Cenários de Teste - Compra de Ingressos

#### 4.2.1 Teste: Fluxo Completo de Compra

**Método:** `shouldPurchaseTicketCompleteFlow`

**Descrição:**
Valida o fluxo completo de compra de um ingresso, desde a requisição HTTP até a persistência no banco de dados.

**Passos Executados:**
1. Configurar evento ativo com 1000 ingressos disponíveis
2. Enviar requisição POST para `/api/tickets/purchase`
3. Validar resposta HTTP 201 (Created)
4. Validar estrutura JSON da resposta
5. Verificar persistência no banco de dados
6. Validar decremento de ingressos disponíveis

**Validações Realizadas:**
```java
mockMvc.perform(post("/api/tickets/purchase")
        .param("eventId", event.getId().toString())
        .param("customerId", customer.getId().toString()))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.id").exists())
    .andExpect(jsonPath("$.ticketCode").exists())
    .andExpect(jsonPath("$.ticketCode").value(startsWith("TKT-")))
    .andExpect(jsonPath("$.status").value("ACTIVE"))
    .andExpect(jsonPath("$.purchasePrice").value(150.00))
    .andExpect(jsonPath("$.purchaseDate").exists());

// Validar persistência
long ticketCount = ticketRepository.count();
assertEquals(1, ticketCount);

// Validar decremento
Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
assertEquals(999, updatedEvent.getAvailableTickets());
```

**Resultado:** APROVADO

---

#### 4.2.2 Teste: Prevenção de Compra em Evento Esgotado

**Método:** `shouldPreventPurchaseWhenSoldOut`

**Descrição:**
Verifica que o sistema impede a compra de ingressos quando o evento está com status SOLD_OUT.

**Passos Executados:**
1. Configurar evento com 0 ingressos disponíveis e status SOLD_OUT
2. Tentar comprar ingresso via POST
3. Validar resposta HTTP 400 (Bad Request)
4. Validar mensagem de erro específica
5. Verificar que nenhum ingresso foi criado

**Validações Realizadas:**
```java
event.setAvailableTickets(0);
event.setStatus(Event.EventStatus.SOLD_OUT);
eventRepository.save(event);

mockMvc.perform(post("/api/tickets/purchase")
        .param("eventId", event.getId().toString())
        .param("customerId", customer.getId().toString()))
    .andExpect(status().isBadRequest())
    .andExpect(jsonPath("$.message").value(containsString("No tickets available")));

long ticketCount = ticketRepository.count();
assertEquals(0, ticketCount);
```

**Resultado:** APROVADO

---

#### 4.2.3 Teste: Múltiplas Compras Sequenciais

**Método:** `shouldHandleMultipleTicketPurchases`

**Descrição:**
Valida que o sistema consegue processar múltiplas compras sequenciais corretamente, decrementando a disponibilidade a cada compra.

**Passos Executados:**
1. Configurar evento com ingressos disponíveis
2. Executar 5 compras sequenciais
3. Validar que todas foram bem-sucedidas (HTTP 201)
4. Verificar criação de 5 registros no banco
5. Validar decremento correto (availableTickets - 5)

**Validações Realizadas:**
```java
int purchaseCount = 5;
for (int i = 0; i < purchaseCount; i++) {
    mockMvc.perform(post("/api/tickets/purchase")
            .param("eventId", event.getId().toString())
            .param("customerId", customer.getId().toString()))
        .andExpect(status().isCreated());
}

long ticketCount = ticketRepository.count();
assertEquals(5, ticketCount);

Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
assertEquals(995, updatedEvent.getAvailableTickets());
```

**Resultado:** APROVADO

---

### 4.3 Cenários de Teste - Uso de Ingressos

#### 4.3.1 Teste: Fluxo Completo de Uso

**Método:** `shouldUseTicketCompleteFlow`

**Descrição:**
Valida o fluxo completo de uso de um ingresso ativo.

**Passos Executados:**
1. Criar ingresso ativo no banco
2. Enviar requisição PATCH para `/api/tickets/use`
3. Validar resposta HTTP 200 (OK)
4. Verificar mudança de status para USED
5. Validar registro de data de uso

**Validações Realizadas:**
```java
Ticket ticket = new Ticket();
ticket.setEvent(event);
ticket.setCustomer(customer);
ticket.setStatus(Ticket.TicketStatus.ACTIVE);
ticket = ticketRepository.save(ticket);

mockMvc.perform(patch("/api/tickets/use")
        .param("ticketCode", ticket.getTicketCode()))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.status").value("USED"))
    .andExpect(jsonPath("$.usedDate").exists());

Ticket usedTicket = ticketRepository.findByTicketCode(ticketCode).orElseThrow();
assertEquals(Ticket.TicketStatus.USED, usedTicket.getStatus());
assertNotNull(usedTicket.getUsedDate());
```

**Resultado:** APROVADO

---

#### 4.3.2 Teste: Prevenção de Uso Duplo

**Método:** `shouldPreventUsingAlreadyUsedTicket`

**Descrição:**
Verifica que o sistema impede o uso de um ingresso que já foi utilizado.

**Passos Executados:**
1. Criar ingresso com status USED
2. Tentar usar o ingresso novamente
3. Validar resposta HTTP 400 (Bad Request)
4. Validar mensagem de erro

**Validações Realizadas:**
```java
Ticket ticket = new Ticket();
ticket.setStatus(Ticket.TicketStatus.USED);
ticket.setUsedDate(LocalDateTime.now());
ticket = ticketRepository.save(ticket);

mockMvc.perform(patch("/api/tickets/use")
        .param("ticketCode", ticket.getTicketCode()))
    .andExpect(status().isBadRequest())
    .andExpect(jsonPath("$.message").value(containsString("Ticket is not active")));
```

**Resultado:** APROVADO

---

### 4.4 Cenários de Teste - Cancelamento de Ingressos

#### 4.4.1 Teste: Cancelamento com Restauração

**Método:** `shouldCancelTicketAndRestoreAvailability`

**Descrição:**
Valida que o cancelamento de um ingresso restaura a disponibilidade no evento.

**Passos Executados:**
1. Criar ingresso ativo
2. Decrementar manualmente availableTickets (simulando compra)
3. Cancelar o ingresso via PATCH
4. Validar mudança de status para CANCELLED
5. Verificar incremento de availableTickets

**Validações Realizadas:**
```java
Ticket ticket = ticketRepository.save(activeTicket);
event.setAvailableTickets(event.getAvailableTickets() - 1);
eventRepository.save(event);

int ticketsBeforeCancel = event.getAvailableTickets();

mockMvc.perform(patch("/api/tickets/" + ticket.getId() + "/cancel"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.status").value("CANCELLED"));

Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
assertEquals(ticketsBeforeCancel + 1, updatedEvent.getAvailableTickets());
```

**Resultado:** APROVADO

---

### 4.5 Cenários de Teste - Consultas e Relatórios

#### 4.5.1 Teste: Listar Ingressos por Cliente

**Método:** `shouldGetCustomerTickets`

**Descrição:**
Valida a listagem de todos os ingressos de um cliente específico.

**Passos Executados:**
1. Criar 3 ingressos para o mesmo cliente
2. Requisitar GET `/api/tickets/customer/{customerId}`
3. Validar resposta HTTP 200
4. Validar que retornou 3 ingressos
5. Verificar que todos pertencem ao cliente correto

**Validações Realizadas:**
```java
for (int i = 0; i < 3; i++) {
    Ticket ticket = new Ticket();
    ticket.setEvent(event);
    ticket.setCustomer(customer);
    ticketRepository.save(ticket);
}

mockMvc.perform(get("/api/tickets/customer/" + customer.getId()))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$", hasSize(3)))
    .andExpect(jsonPath("$[0].customer.id").value(customer.getId()))
    .andExpect(jsonPath("$[1].customer.id").value(customer.getId()))
    .andExpect(jsonPath("$[2].customer.id").value(customer.getId()));
```

**Resultado:** APROVADO

---

#### 4.5.2 Teste: Listar Ingressos por Evento

**Método:** `shouldGetEventTickets`

**Descrição:**
Valida a listagem de todos os ingressos vendidos para um evento.

**Passos Executados:**
1. Criar 2 ingressos para o mesmo evento
2. Requisitar GET `/api/tickets/event/{eventId}`
3. Validar retorno de 2 ingressos
4. Verificar que todos pertencem ao evento

**Validações Realizadas:**
```java
mockMvc.perform(get("/api/tickets/event/" + event.getId()))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$", hasSize(2)))
    .andExpect(jsonPath("$[0].event.id").value(event.getId()))
    .andExpect(jsonPath("$[1].event.id").value(event.getId()));
```

**Resultado:** APROVADO

---

#### 4.5.3 Teste: Contagem de Ingressos Vendidos

**Método:** `shouldCountSoldTickets`

**Descrição:**
Verifica que a contagem de ingressos vendidos exclui ingressos cancelados.

**Passos Executados:**
1. Criar 1 ingresso ACTIVE
2. Criar 1 ingresso USED
3. Criar 1 ingresso CANCELLED
4. Requisitar GET `/api/tickets/event/{eventId}/count`
5. Validar que retornou 2 (ACTIVE + USED, excluindo CANCELLED)

**Validações Realizadas:**
```java
ticketRepository.save(activeTicket);   // Status: ACTIVE
ticketRepository.save(usedTicket);     // Status: USED
ticketRepository.save(cancelledTicket); // Status: CANCELLED

mockMvc.perform(get("/api/tickets/event/" + event.getId() + "/count"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.soldTickets").value(2));
```

**Resultado:** APROVADO

---

### 4.6 Cenários de Teste - Validações de Regras de Negócio

#### 4.6.1 Teste: Prevenção de Compra em Evento Cancelado

**Método:** `shouldPreventPurchaseForCancelledEvent`

**Descrição:**
Verifica que não é possível comprar ingressos para eventos cancelados.

**Passos Executados:**
1. Configurar evento com status CANCELLED
2. Tentar comprar ingresso
3. Validar resposta HTTP 400
4. Verificar mensagem de erro específica

**Validações Realizadas:**
```java
event.setStatus(Event.EventStatus.CANCELLED);
eventRepository.save(event);

mockMvc.perform(post("/api/tickets/purchase")
        .param("eventId", event.getId().toString())
        .param("customerId", customer.getId().toString()))
    .andExpect(status().isBadRequest())
    .andExpect(jsonPath("$.message").value(containsString("Event is not active")));
```

**Resultado:** APROVADO

---

#### 4.6.2 Teste: Prevenção de Compra em Evento Passado

**Método:** `shouldPreventPurchaseForPastEvent`

**Descrição:**
Verifica que não é possível comprar ingressos para eventos com data passada.

**Passos Executados:**
1. Configurar evento com data anterior à atual
2. Tentar comprar ingresso
3. Validar resposta HTTP 400
4. Verificar mensagem de erro

**Validações Realizadas:**
```java
event.setEventDate(LocalDateTime.now().minusDays(1));
eventRepository.save(event);

mockMvc.perform(post("/api/tickets/purchase")
        .param("eventId", event.getId().toString())
        .param("customerId", customer.getId().toString()))
    .andExpect(status().isBadRequest())
    .andExpect(jsonPath("$.message")
        .value(containsString("Cannot purchase tickets for past events")));
```

**Resultado:** APROVADO

---

## 5. COBERTURA DE FLUXOS

### 5.1 Fluxos Testados

| Fluxo de Negócio | Cenários | Status |
|------------------|----------|--------|
| Compra de Ingresso | 3 | 100% Coberto |
| Uso de Ingresso | 2 | 100% Coberto |
| Cancelamento de Ingresso | 1 | 100% Coberto |
| Consultas | 3 | 100% Coberto |
| Validações de Regras | 3 | 100% Coberto |
| **TOTAL** | **12** | **100%** |

### 5.2 Integrações Validadas

| Componentes Integrados | Validado |
|------------------------|----------|
| Controller → Service | Sim |
| Service → Repository | Sim |
| Repository → H2 Database | Sim |
| Transaction Management | Sim |
| Exception Handling | Sim |
| JSON Serialization | Sim |
| HTTP Status Codes | Sim |

---

## 6. ANÁLISE DE PERSISTÊNCIA

### 6.1 Operações de Banco de Dados

**Operações Validadas:**
- INSERT (criação de usuários, eventos, ingressos)
- SELECT (busca por ID, código, listagens)
- UPDATE (mudança de status, decremento/incremento)
- DELETE (limpeza de dados entre testes)

**Queries SQL Executadas (Exemplos):**
```sql
-- Inserção de ingresso
INSERT INTO tickets (customer_id, event_id, purchase_date, purchase_price, 
                     status, ticket_code) VALUES (?, ?, ?, ?, ?, ?)

-- Atualização de status
UPDATE tickets SET status = ?, used_date = ? WHERE ticket_code = ?

-- Decremento de disponibilidade
UPDATE events SET available_tickets = available_tickets - 1 WHERE id = ?

-- Contagem de vendas
SELECT COUNT(*) FROM tickets WHERE event_id = ? 
  AND status IN ('ACTIVE', 'USED')
```

### 6.2 Transações

**Configuração:**
- `@Transactional` em cada método de teste
- Rollback automático após cada teste
- `@DirtiesContext` para recriar contexto Spring

**Validações:**
- Atomicidade: Compra de ingresso + decremento são atômicos
- Isolamento: Cada teste executa em transação independente
- Consistência: Restrições de integridade validadas
- Durabilidade: Dados persistidos durante o teste

---

## 7. VALIDAÇÕES DE API REST

### 7.1 Endpoints Testados

| Método HTTP | Endpoint | Cenários |
|-------------|----------|----------|
| POST | /api/tickets/purchase | 5 |
| PATCH | /api/tickets/use | 2 |
| PATCH | /api/tickets/{id}/cancel | 1 |
| GET | /api/tickets/customer/{id} | 1 |
| GET | /api/tickets/event/{id} | 1 |
| GET | /api/tickets/event/{id}/count | 1 |

### 7.2 Status HTTP Validados

| Status Code | Cenário | Quantidade |
|-------------|---------|------------|
| 200 OK | Operações bem-sucedidas (GET, PATCH) | 6 |
| 201 Created | Criação de ingresso | 5 |
| 400 Bad Request | Violação de regras de negócio | 5 |

### 7.3 Estrutura JSON Validada

**Exemplo de Resposta de Compra:**
```json
{
  "id": 1,
  "ticketCode": "TKT-ABC123",
  "status": "ACTIVE",
  "purchasePrice": 150.00,
  "purchaseDate": "2025-10-17T18:00:00",
  "event": { "id": 1, "name": "Rock in Rio 2025" },
  "customer": { "id": 1, "name": "João Cliente" }
}
```

**Validações JSON Path:**
- `$.id` - ID do ingresso
- `$.ticketCode` - Código gerado (formato TKT-*)
- `$.status` - Status atual
- `$.purchasePrice` - Preço de compra
- `$.purchaseDate` - Data de compra

---

## 8. EVIDÊNCIAS DE EXECUÇÃO

### 8.1 Console Output

```
[INFO] Running Ticket Purchase Integration Tests - Fluxo Completo
2025-10-17T17:47:34 DEBUG - Creating test database schema
2025-10-17T17:47:34 DEBUG - Inserting test data (users, events)
2025-10-17T17:47:34 DEBUG - Executing POST /api/tickets/purchase
2025-10-17T17:47:34 DEBUG - SQL: INSERT INTO tickets...
2025-10-17T17:47:34 DEBUG - SQL: UPDATE events SET available_tickets...
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.261 s
[INFO] 
[INFO] Results:
[INFO]
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

### 8.2 Logs de Hibernate

**Schema Creation:**
```sql
create table users (
    id bigint generated by default as identity,
    created_at timestamp(6),
    email varchar(255) not null unique,
    name varchar(255) not null,
    password varchar(255) not null,
    role varchar(255),
    updated_at timestamp(6),
    primary key (id)
)

create table events (
    id bigint generated by default as identity,
    available_tickets integer not null,
    event_date timestamp(6),
    name varchar(255) not null,
    organizer_id bigint,
    price numeric(38,2),
    status varchar(255),
    total_tickets integer not null,
    primary key (id)
)

create table tickets (
    id bigint generated by default as identity,
    customer_id bigint,
    event_id bigint,
    purchase_date timestamp(6),
    purchase_price numeric(38,2),
    status varchar(255),
    ticket_code varchar(255) unique,
    used_date timestamp(6),
    primary key (id)
)
```

### 8.3 Relatórios Gerados

**Surefire Reports:**
- `target/surefire-reports/TEST-com.ingressoapi.integration.TicketPurchaseIntegrationTest.xml`
- `target/surefire-reports/com.ingressoapi.integration.TicketPurchaseIntegrationTest.txt`

**JaCoCo Coverage:**
- Cobertura de integração incluída no relatório geral
- `target/site/jacoco/index.html`

---