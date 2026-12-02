# Ponte Pedidos — Integração com ERP

> **Projeto demonstrativo de portfólio com dados fictícios e ERP simulado.** Não representa uma integração contratada por um cliente nem uma conexão real com SAP Business One.

API para receber pedidos de um canal externo, garantir idempotência, acompanhar tentativas de envio e permitir reprocessamento após falhas. O foco é demonstrar decisões comuns em integrações corporativas sem expor código ou dados de projetos profissionais.

## Problema demonstrado

Canais comerciais podem reenviar o mesmo pedido, e sistemas externos podem ficar temporariamente indisponíveis. A aplicação evita duplicidade pelo identificador externo, preserva o histórico e permite recuperar pedidos com erro.

## Funcionalidades

- Recebimento e validação de pedidos.
- Idempotência por `externalId`.
- Adaptador `ErpGateway` com implementação fictícia e substituível.
- Estados `RECEBIDO`, `PROCESSANDO`, `INTEGRADO` e `ERRO`.
- Contador de tentativas, código retornado pelo ERP e última mensagem de erro.
- Histórico cronológico de recebimento, tentativas, falhas e sucessos.
- Reprocessamento restrito a pedidos com erro.
- OpenAPI/Swagger e autenticação HTTP Basic para a API.
- Testes de integração e dados fictícios iniciais.

## Stack

Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security, PostgreSQL, Flyway, SpringDoc OpenAPI, JUnit, MockMvc e Docker.

## Arquitetura

```mermaid
sequenceDiagram
    participant C as Canal de vendas
    participant A as Ponte Pedidos API
    participant B as PostgreSQL
    participant E as ERP fictício
    C->>A: POST /api/pedidos + externalId
    A->>B: Consulta por externalId
    alt Pedido já existe
        A-->>C: Retorna pedido existente
    else Novo pedido
        A->>B: Persiste pedido e evento
        A->>E: Envia pedido
        alt Sucesso
            A->>B: INTEGRADO + código ERP
        else Falha
            A->>B: ERRO + motivo + evento
        end
        A-->>C: Situação rastreável
    end
```

## Executar com Docker

```bash
docker compose up --build
```

- API: `http://localhost:8080/api/pedidos`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Usuário local: `admin`
- Senha local: `admin123`

Use `.env.example` como base para substituir as credenciais padrão.

## Exemplo de pedido integrado

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "externalId": "PED-LOJA-1001",
    "clienteNome": "Comercial Exemplo",
    "clienteEmail": "compras@exemplo.test",
    "valorTotal": 249.90,
    "falhaNaPrimeiraTentativa": false
  }'
```

Para observar o fluxo de recuperação, envie outro pedido com `falhaNaPrimeiraTentativa: true` e depois execute:

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/pedidos/ID/reprocessar
curl -u admin:admin123 http://localhost:8080/api/pedidos/ID/eventos
```

## Executar localmente

```bash
docker compose up -d postgres
# Windows
mvnw.cmd spring-boot:run
# Linux/macOS
sh mvnw spring-boot:run
```

## Testes

```bash
mvnw.cmd test
```

Os testes cobrem autenticação, validação, idempotência, falha, reprocessamento e proteção contra reprocessamento indevido.

## Endpoints

| Método | Endpoint | Finalidade |
|---|---|---|
| GET/POST | `/api/pedidos` | Listar ou receber pedidos |
| GET | `/api/pedidos/{id}` | Consultar situação |
| POST | `/api/pedidos/{id}/reprocessar` | Recuperar pedido com erro |
| GET | `/api/pedidos/{id}/eventos` | Consultar trilha da integração |

## Decisões e limites

- O processamento é síncrono para manter a demonstração simples. Em um cenário com maior volume, pode ser substituído por fila e workers.
- A transação registra a falha como estado de negócio; isso permite consulta e reprocessamento.
- Não há autenticação OAuth, assinatura de webhook, agendamento automático de retries ou comunicação com um ERP real.
- Uma evolução natural seria adicionar backoff exponencial, dead-letter queue, métricas e um adaptador SAP Service Layer em projeto autorizado.

## Autor

Desenvolvido por [Deiverson Amorim](https://github.com/Sana-Dev-X) como demonstração técnica de integrações com Java e Spring Boot.
