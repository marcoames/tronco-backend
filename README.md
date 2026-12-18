# Tronco Backend

API REST para uma plataforma de hospedagem em cabanas. Permite cadastrar e autenticar usuários com JWT, consultar e gerenciar cabanas e controlar reservas.

## Tecnologias e arquitetura

- Java 21 e Spring Boot
- PostgreSQL, Spring Data JPA e Flyway
- Spring Security com autenticação JWT
- Arquitetura em camadas: `controller`, `service`, `repository`, `entity`, `dto` e `mapper`

## Executar localmente

Requisitos: Java 21, Maven e um PostgreSQL disponível. Crie um arquivo `.env` na raiz do projeto:

```dotenv
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<banco>
SPRING_DATASOURCE_USERNAME=<usuario>
SPRING_DATASOURCE_PASSWORD=<senha>
JWT_SECRET=<segredo-jwt>
FRONTEND_URL=http://localhost:5173
```

Não versione credenciais ou segredos. Inicie a aplicação:

```bash
mvn spring-boot:run
```

A aplicação usa a porta `8080` localmente e a variável `PORT` quando executada no Render.

## Banco de dados

As migrações ficam em `src/main/resources/db/migration`. Em um banco vazio, o Flyway cria as tabelas e carrega os dados de demonstração. Em um banco existente sem histórico do Flyway, a configuração cria um baseline na versão 2, aplica as migrações posteriores e o Hibernate valida o schema.

Após a versão 2, novas alterações de schema são aplicadas por migrações versionadas; não edite migrações já executadas. O serviço requer `JWT_SECRET` configurado no `.env` local e nas variáveis do Render.

## API

| Área | Rotas principais | Acesso |
|---|---|---|
| Autenticação | `POST /api/v1/auth/register`, `POST /api/v1/auth/login` | Público |
| Cabanas | `GET /api/v1/cabanas`, `/{id}`, `/search`, `/available` | Público |
| Cabanas | `GET /usuario/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` | JWT; proprietário ou ADMIN conforme a operação |
| Reservas | `GET`, `POST`, `PUT`, `DELETE` em `/api/v1/reservas` | JWT; algumas operações são restritas ao ADMIN ou ao dono |
| Usuários | `/api/v1/usuarios` e subrotas | JWT; acesso próprio ou ADMIN conforme a operação |

O Swagger UI fica em `http://localhost:8080/swagger-ui.html`; a especificação OpenAPI fica em `http://localhost:8080/v3/api-docs`. Endpoints protegidos recebem o JWT como Bearer token.

### Postman

Importe [`postman/TRONCO.postman_collection.json`](postman/TRONCO.postman_collection.json) no Postman. Por padrão, `baseUrl` aponta para `http://localhost:8080`. Para testar a API no Render, altere `baseUrl` para `https://tronco-backend.onrender.com`.

Execute as pastas `Auth`, `Usuarios`, `Cabanas` e `Reservas` nessa ordem. Nas requests de criação e atualização de cabana, selecione o arquivo `uploads/images/cabana-aconchego.jpg` no campo `imagem`, ou use qualquer imagem válida. A pasta `Limpeza` remove a cabana e o usuário criados pelo fluxo; execute-a ao final.

Uploads aceitam arquivos JPG ou PNG de até 10 MB. Novas reservas não aceitam check-in no passado; exclusões de usuários ou cabanas com registros relacionados retornam `409 Conflict`.

### Fluxo de autenticação

Cadastre um usuário:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Demo User","email":"demo@example.com","senha":"senha-temporaria"}'
```

Faça login com os mesmos dados:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","senha":"senha-temporaria"}'
```

A resposta contém o campo `token`. Use-o para acessar uma rota protegida:

```bash
curl http://localhost:8080/api/v1/usuarios/profile \
  -H 'Authorization: Bearer <token>'
```

## Testes

Execute os testes comuns:

```bash
mvn test
```

O teste de conexão com PostgreSQL é opt-in:

```bash
mvn test -DrunPostgresIntegration=true
```

## Hospedagem

O backend está hospedado no Render como serviço web e utiliza um banco PostgreSQL. A URL e as credenciais do banco são configuradas como variáveis de ambiente no serviço. As migrações Flyway são executadas quando a aplicação inicia.

Uploads de imagem são gravados em `uploads/images` e servidos pela rota `/images/...`.
