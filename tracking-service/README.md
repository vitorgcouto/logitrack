# tracking-service (porta 8085)
Guarda o histórico de rastreio de cada pedido no MongoDB (`trackingdb`), alimentado pelos eventos do Kafka.
`GET /rastreio/{pedidoId}` devolve os eventos em ordem cronológica (CLIENTE só vê os próprios).
- Variáveis: `JWT_SECRET` (obrigatória), `MONGO_URI`, `KAFKA_BOOTSTRAP`.
- Swagger: `/swagger-ui.html`. Testes: `mvn test`.
