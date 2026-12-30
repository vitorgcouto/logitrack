# LogiTrack

Sistema de rastreamento de entregas em microsserviços (Spring Boot, JWT, Kafka, PostgreSQL, MongoDB, Docker).

## Arquitetura

```
Cliente --> auth-service (8081) --> user-service (8082) --> postgres userdb (5433)
Cliente --> order-service (8083) --> postgres orderdb (5434)
                 |  Kafka: order-created, order-status-changed
                 +--> delivery-service (8084) --> postgres deliverydb (5435)
                 +--> tracking-service (8085) --> MongoDB trackingdb (27017)
```

| Serviço | Porta | Responsabilidade | Banco |
|---|---|---|---|
| auth-service | 8081 | Login: confere credenciais no user-service e emite o JWT | - |
| user-service | 8082 | Cadastro e validação de usuários (ADMIN, CLIENTE, ENTREGADOR) | PostgreSQL 5433 |
| order-service | 8083 | Pedidos e regras de status; publica eventos | PostgreSQL 5434 |
| delivery-service | 8084 | Entregadores e atribuição automática de entregas | PostgreSQL 5435 |
| tracking-service | 8085 | Histórico de rastreio de cada pedido | MongoDB 27017 |

Infra: Kafka (9092), MongoDB (27017), LocalStack com SQS e DynamoDB (4566).
Cada serviço tem seu próprio banco, sem chave estrangeira entre serviços (*database per service*).
O tracking usa MongoDB; o LocalStack sobe no Compose, mas nenhum serviço o usa ainda.

## Segurança (JWT)

- `POST /auth/login` devolve um token assinado com `JWT_SECRET` (HS256, 60 min, claims `sub` = id do usuário e `role`).
- Todos os serviços validam o token com a **mesma** `JWT_SECRET`. Sem token válido: **401**. Papel não autorizado: **403**.
- O id do usuário (por exemplo, o dono do pedido) vem do token, nunca do JSON.
- Mensagem de login idêntica para e-mail inexistente e senha errada (evita descobrir e-mails cadastrados).

| Endpoint | Papel |
|---|---|
| `POST /users` | público (cria CLIENTE) |
| `POST /users/entregadores` | ADMIN |
| `GET /users`, `GET /users/{id}` | ADMIN |
| `POST /pedidos`, `GET /pedidos/meus` | CLIENTE |
| `GET /pedidos` | ADMIN |
| `GET /pedidos/{id}` | logado (CLIENTE só o próprio) |
| `PATCH /pedidos/{id}/status` | ENTREGADOR, ADMIN |
| `PATCH /pedidos/{id}/cancelar` | CLIENTE (o próprio), ADMIN |
| `POST/GET /entregadores` | ADMIN |
| `GET /entregas` | ADMIN |
| `GET /entregas/minhas` | ENTREGADOR |
| `GET /entregas/pedido/{id}` | ADMIN, ENTREGADOR |
| `GET /rastreio/{pedidoId}` | logado (CLIENTE só o próprio) |

## Status do pedido

`CRIADO -> COLETADO -> EM_ROTA -> ENTREGUE`. O cancelamento só é permitido a partir de `CRIADO`.
A regra está no enum `StatusPedido.podeIrPara`; transição inválida devolve **409**.

## Eventos Kafka

| Tópico | Quem publica | Quem consome | Conteúdo |
|---|---|---|---|
| `order-created` | order-service | delivery-service, tracking-service | pedidoId, usuarioId, produto, endereco, criadoEm |
| `order-status-changed` | order-service | delivery-service, tracking-service | pedidoId, usuarioId, status, ocorridoEm |

O delivery-service atribui o primeiro entregador disponível ao receber `order-created`.
Se não houver nenhum, a entrega fica `AGUARDANDO_ENTREGADOR` até um entregador ser liberado ou cadastrado.

## Como rodar

Pré-requisitos: Docker e Docker Compose.

```bash
cp .env.example .env     # edite e coloque o seu JWT_SECRET
docker compose up --build
```

- ADMIN inicial: `admin@logitrack.com` / `admin123` (variáveis `ADMIN_EMAIL` e `ADMIN_SENHA` do user-service). Troque fora de ambiente de estudo.
- Swagger de cada serviço: `http://localhost:<porta>/swagger-ui.html` (use "Authorize" com o token).

### Fluxo de teste

1. `POST :8082/users` cria o cliente; `POST :8081/auth/login` com ele devolve o token CLIENTE.
2. Login do admin e `POST :8082/users/entregadores` cria o usuário do entregador; anote o `id`.
3. Com o token ADMIN: `POST :8084/entregadores` com `{"usuarioId": <id>, "nome": "..."}`.
4. Com o token CLIENTE: `POST :8083/pedidos` com `{"produto": "...", "endereco": "..."}`.
5. `GET :8084/entregas/pedido/{id}` (ADMIN) mostra o entregador atribuído.
6. Com o token do entregador: `PATCH :8083/pedidos/{id}/status` com `COLETADO`, depois `EM_ROTA`, depois `ENTREGUE`.
7. `GET :8085/rastreio/{id}` mostra o histórico.

### Rodar na IDE

Suba só a infra (`docker compose up postgres postgres-order postgres-delivery mongo kafka`) e rode cada serviço
com a variável de ambiente `JWT_SECRET` na configuração de execução. Os padrões do YAML apontam para `localhost`.

## Testes

`mvn test` dentro de cada serviço (JUnit 5 + Mockito, camada Service).
