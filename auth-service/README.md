# auth-service (porta 8081)
Emite o JWT. `POST /auth/login` com `{"email","senha"}` chama o user-service (`/users/validar`) e devolve `{"token","tipo"}`.
Credenciais inválidas: 401 com a mensagem "Usuário ou senha inválidos".
- Variáveis: `JWT_SECRET` (obrigatória), `USER_SERVICE_URL`.
- Swagger: `/swagger-ui.html`. Testes: `mvn test`.
