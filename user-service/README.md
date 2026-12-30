# user-service (porta 8082)
Cadastro e validação de usuários. Banco PostgreSQL `userdb` (porta 5433). Senhas com BCrypt.
- `POST /users` (público, cria CLIENTE), `POST /users/entregadores` (ADMIN), `POST /users/validar` (usado pelo auth-service), `GET /users` e `GET /users/{id}` (ADMIN).
- Cria um ADMIN inicial ao subir (`ADMIN_EMAIL`, `ADMIN_SENHA`).
- Variáveis: `JWT_SECRET` (obrigatória), `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- Swagger: `/swagger-ui.html`. Testes: `mvn test`.
