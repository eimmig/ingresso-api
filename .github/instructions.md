# 🧪 Plano de Teste: Sistema de Gestão de Ingressos

## 📘 Introdução

### Finalidade
Este Plano de Teste para o **Sistema de Gestão de Ingressos** tem como objetivos:

- Identificar os itens que devem ser inspecionados pelos testes.  
- Descrever a abordagem de teste que será usada.  
- Definir os recursos necessários e o cronograma para o esforço de teste.  
- Listar os elementos liberados do projeto de teste.

---

## 🎯 Escopo

Serão realizados testes **unitários**, **de mutação**, **de integração** e **de sistema** para as quatro áreas principais do sistema:

1. Gestão de Usuários  
2. Gestão de Eventos  
3. Venda de Ingressos  
4. Geração de Relatórios  

Os testes visam garantir a **qualidade funcional** e serão executados ao longo das próximas práticas de laboratório.

---

## 🧩 Itens-Alvo dos Testes

| Item-Alvo              | Fator de Risco (1–5) | Prioridade |
|-------------------------|----------------------|-------------|
| Venda de Ingressos      | 5                    | 1           |
| Gestão de Eventos       | 4                    | 2           |
| Gestão de Usuários      | 3                    | 3           |
| Geração de Relatórios   | 2                    | 4           |

> O **Fator de Risco** representa o impacto no negócio caso o item falhe.  
> A **Venda de Ingressos** é, portanto, o caso de maior prioridade.

---

## ⚙️ Planejamento e Estratégia dos Testes

### 🔹 Testes Unitários

- **Objetivo:** Verificar a correção lógica de cada método isoladamente, assegurando que as regras de negócio estão corretas.  
- **Escopo:** Métodos das classes de serviço (`UserService`, `EventService`, `TicketService`, etc.), com dependências externas **mockadas**.  
- **Ferramentas:** JUnit 5 e Mockito.  
- **Critério de Êxito:** Cobertura de código ≥ **85%** nas classes de serviço.

---

### 🔹 Testes de Mutação

- **Objetivo:** Avaliar a **qualidade e eficácia** da suíte de testes unitários.  
- **Escopo:** Classes que já possuem cobertura de testes unitários.  
- **Ferramenta:** Pitest.  
- **Critério de Êxito:** Índice de mutação ≥ **80%**.

---

### 🔹 Testes de Integração

- **Objetivo:** Validar a **interação entre camadas** e a comunicação com o banco de dados.  
- **Escopo:** Fluxos que envolvem múltiplas classes, como a **compra de ingresso**.  
- **Ferramentas:** JUnit 5, Spring Test e banco de dados em memória (H2).  
- **Critério de Êxito:** 100% dos cenários de integração executados com sucesso, com persistência e recuperação corretas.

---

### 🔹 Testes de Sistema (End-to-End)

- **Objetivo:** Validar o sistema completo sob a perspectiva do usuário final.  
- **Escopo:** Casos de uso principais:
  1. Login de usuário  
  2. Criação de evento  
  3. Consulta de eventos disponíveis  
  4. Compra de ingresso  
  5. Geração de relatório de vendas  
- **Ferramenta:** Selenium WebDriver.  
- **Critério de Êxito:** Todos os fluxos críticos executados com sucesso, sem falhas impeditivas.

---

## 🧱 Necessidades Ambientais

### 💻 Hardware Básico

| Recurso       | Quantidade | Descrição |
|----------------|-------------|------------|
| PC de Teste     | 1           | Estação padrão com acesso à rede |

---

### 🧰 Software Necessário

| Elemento | Versão | Observações |
|-----------|---------|--------------|
| Windows 11 / Linux | - | Sistema operacional |
| Google Chrome | Última | Navegador de testes |
| Java SDK | 17+ | Ambiente de execução |
| PostgreSQL | 16.x | Banco de dados |
| JUnit & Mockito | 5.x | Testes unitários |
| Pitest | Última | Testes de mutação |
| Selenium | Última | Testes end-to-end |

---

## 👥 Responsabilidades e Equipe

| Papel | Quantidade | Responsabilidades |
|--------|-------------|--------------------|
| Analista/Desenvolvedor de Testes | 1 | Implementar, executar e documentar os testes. |
| Gerente de Testes | 1 | Supervisionar o planejamento e consolidar os relatórios. |

---

## ⚠️ Riscos, Dependências e Restrições

- O principal risco é o **tempo limitado**, que pode comprometer a execução completa dos testes.  
- Dependência de ambiente configurado corretamente (banco, mocks, dados de teste).  
- Atrasos na integração contínua podem impactar os testes automatizados.

---

## ✅ Conclusão

Este plano de teste garante uma abordagem **estruturada e completa** para validar o Sistema de Gestão de Ingressos, permitindo que a equipe utilize ferramentas de automação e métricas objetivas para avaliar a qualidade da API.

---

> **Sugestão para o Copilot:**  
> Use este arquivo como guia para gerar os testes automatizados para cada módulo da API (`UserService`, `EventService`, `TicketService`, `ReportService`), conforme o escopo definido acima.
