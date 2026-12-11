# MiniLoja — Backend

API REST em Spring Boot 3.5 / Java 21 / PostgreSQL / JWT. Feita para o front Angular (`miniLojaFrontEnd`).

## Rodar

```bash
cp .env.example .env          # variáveis locais (o .env não vai pro git)
docker compose up -d          # PostgreSQL 16 em localhost:5432 (usa DB_* do .env; cria também o banco miniloja_test)
mvn spring-boot:run           # profile "dev" por padrão (cria o schema via Flyway + roupas de exemplo)
```

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Admin inicial: `admin@miniloja.com` / `Admin@12345` — **troque antes de publicar**.

O front já aponta `/api` para `localhost:8080` pelo `proxy.conf.json`.

## Variáveis de ambiente

O `.env` da raiz é lido pelo Spring (`spring-dotenv`) e pelo `docker compose`. Em produção, defina as variáveis direto no ambiente.

| Variável | Para quê |
|---|---|
| `SPRING_PROFILES_ACTIVE=prod` | desliga o seed de produtos de exemplo |
| `JWT_SECRET` | **obrigatória**, mínimo 32 caracteres |
| `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | banco |
| `CORS_ALLOWED_ORIGINS` | origens do front, separadas por vírgula |
| `TEST_DB_NAME`, `TEST_JWT_SECRET` | só testes de integração (profile `test`) |

## Endpoints

| Método | Rota | Acesso |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | público (devolvem `{user}`; o token vai no cookie HttpOnly) |
| GET | `/api/products` (`search, category, minPrice, maxPrice, onSale, sort, page, size`), `/api/products/{id}` | público |
| GET | `/api/categories`, `/api/store-info` | público |
| GET/PUT | `/api/users/me` | logado |
| POST/GET | `/api/orders`, `/api/orders/me` (lista; as duas rotas valem), `/api/orders/{id}` | logado (só os próprios) |
| PATCH | `/api/orders/{id}/cancel` | logado (só se `PENDING`) |
| GET/POST/PUT/DELETE | `/api/admin/products[/{id}]` (filtro `status=active\|inactive\|out`) | ADMIN |
| GET/POST/PUT/DELETE | `/api/admin/categories[/{id}]` | ADMIN |
| GET | `/api/admin/orders`, `/api/admin/orders/summary`, `/api/admin/orders/{id}` | ADMIN |
| PATCH | `/api/admin/orders/{id}/status` | ADMIN |

`sort`: `relevance` (hoje = mais recentes), `price_asc`, `price_desc`, `newest`.

Erros seguem sempre `{timestamp, status, error, message, path, fields[]}`:
400 validação · 401 sem token/credencial inválida · 403 sem permissão · 404 · 409 conflito · 422 regra de negócio.

## Regras importantes

- Preço, frete e total do pedido são calculados **no servidor**; o request só manda `productId` + `quantity`.
- Baixa de estoque é um `UPDATE ... WHERE stock >= qty` atômico dentro da transação do pedido (rollback se faltar estoque em qualquer item).
- Status: `PENDING → PAID | CANCELED`, `PAID → SHIPPED | CANCELED`, `SHIPPED → DELIVERED`. Cancelar devolve o estoque.
- Pagamento é **mock**: PIX e cartão aprovam na hora, boleto fica `PENDING` até o admin marcar como pago.
- Excluir produto = soft delete (`active = false`).

## Testes

```bash
mvn test
```

Testes de integração usam `@ActiveProfiles("test")` (`src/test/resources/application-test.yml`: banco `miniloja_test`, sem o seed de exemplo).

## Login com Google

1. Google Cloud Console → *APIs e serviços* → *Tela de permissão OAuth* (tipo Externo, modo teste, adicione seu e-mail como usuário de teste).
2. *Credenciais* → *Criar credenciais* → *ID do cliente OAuth* → tipo **Aplicativo da Web**.
3. Em *Origens JavaScript autorizadas* coloque `http://localhost:4200` (e o domínio de produção depois). Não precisa de URI de redirecionamento.
4. Copie o Client ID para `GOOGLE_CLIENT_ID` no `.env` do back e para `googleClientId` em `src/environments/environment*.ts` do front (o mesmo valor; não é segredo).

Fluxo: botão do Google (front) → ID token → `POST /api/auth/google {credential}` → back valida assinatura/audience/expiração → devolve `{user}` e grava o nosso JWT no cookie. Conta nova nasce como `USER`; conta com o mesmo e-mail é vinculada pelo `google_id`.
