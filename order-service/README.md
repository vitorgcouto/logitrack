# order-service (porta 8083)
Pedidos e regras de status (`StatusPedido.podeIrPara`). Banco PostgreSQL `orderdb` (porta 5434).
Publica `order-created` e `order-status-changed` no Kafka. O dono do pedido vem do JWT.
- Endpoints: ver tabela de papéis no README da raiz.
- Variáveis: `JWT_SECRET` (obrigatória), `DB_URL`, `KAFKA_BOOTSTRAP`.
- Swagger: `/swagger-ui.html`. Testes: `mvn test`.
