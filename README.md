# MiniLoja — Back-end

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Swagger](https://img.shields.io/badge/Docs-Swagger_UI-85EA2D?logo=swagger&logoColor=black)

> **Status:** e-commerce de portfólio (MVP). Este repositório é a API; a loja fica no [miniLojaFrontEnd](https://github.com/joaopedrofuhr45-cmd/miniLojaFrontEnd).

API REST em Spring Boot 3.5 / Java 21 / PostgreSQL / JWT. Feita para o front Angular ([miniLojaFrontEnd](https://github.com/joaopedrofuhr45-cmd/miniLojaFrontEnd)).

## Sumário

- [Destaques](#destaques)
- [Rodar](#rodar)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Arquitetura](#arquitetura)
- [Segurança](#segurança)
- [Endpoints](#endpoints)
- [Regras importantes](#regras-importantes)
- [Testes](#testes)
- [Login com Google](#login-com-google)

## Destaques

- **Preço calculado no servidor:** o pedido só manda `productId` + `quantity`; preço, frete e total são sempre recalculados pela API.
- **Estoque sem corrida:** a baixa é um `UPDATE ... WHERE stock >= qty` atômico dentro da transação — se faltar estoque em qualquer item, o pedido inteiro sofre rollback.
- **Ciclo de vida do pedido:** `PENDING → PAID → SHIPPED → DELIVERED`, com cancelamento devolvendo o estoque.
- **Pagamento mock atrás de uma interface:** `PaymentGateway` separa a regra do provedor — PIX e cartão aprovam na hora, boleto aguarda o admin.
- **Catálogo rico:** busca, filtros (categoria, faixa de preço, promoção), ordenação, paginação e produtos relacionados.
- **Documentação viva:** Swagger UI em `/swagger-ui.html`.

## Rodar

```bash
cp .env.example .env          # variáveis locais (o .env não vai pro git)
docker compose up -d          # PostgreSQL 16 em localhost:5432 (usa DB_* do .env; cria também o banco miniloja_test)
mvn spring-boot:run           # profile "dev" por padrão (cria o schema via Flyway + roupas de exemplo)
```

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Admin inicial: criado no primeiro acesso pelo `DefaultAdminGuard` — defina as credenciais no seu ambiente local e troque a senha antes de publicar. Não publique credenciais no repositório.

O front já aponta `/api` para `localhost:8080` pelo `proxy.conf.json`.

Para ver a loja completa, rode o front em outro terminal:

```bash
# no repositório miniLojaFrontEnd
npm ci
npm start   # http://localhost:4200
```

## Variáveis de ambiente

O `.env` da raiz é lido pelo Spring (`spring-dotenv`) e pelo `docker compose`. Em produção, defina as variáveis direto no ambiente.

| Variável | Para quê |
|---|---|
| `SPRING_PROFILES_ACTIVE=prod` | desliga o seed de produtos de exemplo |
| `JWT_SECRET` | **obrigatória em produção**, mínimo 32 caracteres (em `dev` há um valor de exemplo, e o `.env.example` já traz um) |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | banco (padrão local: `localhost`, `5432`, `miniloja`, `miniloja`, `miniloja`) |
| `DB_SSLMODE` | `prefer` no local, `require` em banco na nuvem (Neon) |
| `CORS_ALLOWED_ORIGINS` | origens do front, separadas por vírgula (padrão `http://localhost:4200`) |
| `COOKIE_SECURE` | `false` só em HTTP local, `true` em produção com HTTPS |
| `GOOGLE_CLIENT_ID` | opcional, vazio desliga o login com Google (veja [Login com Google](#login-com-google)) |
| `TEST_DB_NAME`, `TEST_JWT_SECRET` | só testes de integração (profile `test`) |

## Arquitetura

Pacote raiz: `com.miniloja`. O código é organizado por módulo de negócio, cada um com controller, service, domínio e DTOs próprios:

```
modules/
  auth/      login, cadastro, Google, JWT em cookie, CSRF e rate limit
             (security/: JwtAuthFilter, CsrfCookieFilter, RateLimiter, SecurityConfig)
  product/   catálogo público, vitrine, relacionados e CRUD admin (soft delete)
  category/  categorias da loja
  order/     pedidos do cliente e gestão admin (status, resumo)
  payment/   PaymentGateway + implementação mock
  store/     informações da loja (store-info)
  user/      perfil do usuário logado
shared/      utilitários transversais
```

O fluxo de um pedido:

```
POST /api/orders ──► valida itens ──► baixa estoque (atômica) ──► calcula total
        │                                                          │
        └────────────── pagamento mock ──► PENDING/PAID ◄──────────┘
                              admin avança: SHIPPED ──► DELIVERED
```

## Segurança

- **JWT em cookie `HttpOnly`:** o token nunca vai no corpo da resposta; login e cadastro devolvem só `{user}`.
- **CSRF:** filtro próprio (`CsrfCookieFilter`) protege as requisições que alteram dados.
- **Rate limit:** `RateLimitFilter`/`RateLimiter` seguram abuso nas rotas sensíveis.
- **Admin inicial protegido:** `DefaultAdminGuard` e o aviso no primeiro acesso — troque a senha do admin antes de publicar.
- **Login com Google:** o ID token é validado no servidor (assinatura, audience e expiração) antes de virar sessão.
- **Erros padronizados:** toda falha responde `{timestamp, status, error, message, path, fields[]}`.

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

## Autor

João Pedro Fuhr — projeto de portfólio.
