# delivery-service (porta 8084)
Cadastro de entregadores (guarda o `usuarioId` do user-service) e atribuição automática de entregas.
Consome `order-created` (atribui entregador) e `order-status-changed` (ENTREGUE ou CANCELADO libera o entregador).
Banco PostgreSQL `deliverydb` (porta 5435).
- Variáveis: `JWT_SECRET` (obrigatória), `DB_URL`, `KAFKA_BOOTSTRAP`.
- Swagger: `/swagger-ui.html`. Testes: `mvn test`.
