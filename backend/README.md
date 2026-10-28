# 🗼 Backend MVP — Torre de Rádio de Varsóvia (E-commerce & Merch)

API RESTful construída com **Java 17**, **Spring Boot 3**, **Spring Security (JWT)**, **PostgreSQL** e integração com **Mercado Pago**.

---

## 🚀 Arquitetura e Decisões de Design

| Requisito | Solução Implementada |
| :--- | :--- |
| **Banco de Dados** | PostgreSQL com Spring Data JPA e Docker Compose (`docker-compose.yml`). |
| **Imagens** | Upload via `/api/admin/upload-imagem`, gravação em disco local (`/uploads/`) e **apenas a URL relativa salva no Postgres** (evita inchaço de BYTEA). |
| **Estoque** | Entidade `VariacaoEstoque` (tamanhos P, M, G, etc.) com **Lock Pessimista (`PESSIMISTIC_WRITE`)** no banco de dados para evitar compra concorrente simultânea do mesmo item. |
| **Cálculos de Preço** | O front **nunca** define preços. O `CalculadoraPedidoService` busca os preços das entidades no banco e recalcula o total de forma blindada. |
| **Mercado Pago** | Geração de `Preference` com redirecionamento de checkout (`init_point`), URLs de retorno e webhook assíncrono para confirmação de pagamento. |
| **Idempotência** | Suporte ao cabeçalho `X-Idempotency-Key`. Se a requisição cair ou o usuário der duplo clique, o pedido não é duplicado e a resposta anterior é reaproveitada. |
| **Segurança & Login** | Spring Security 6 com autenticação JWT sem estado (*stateless*). Rotas públicas para visitantes e rotas `/api/admin/**` protegidas por role `ROLE_ADMIN`. |
| **CORS** | Configuração explícita para aceitar requisições de portas de frontend comuns (`http://localhost:5500`, `http://127.0.0.1:5500`, etc.). |

---

## 📦 Como Executar

### 1. Iniciar o Banco PostgreSQL via Docker
No terminal, entre na pasta `backend` e execute:
```bash
docker compose up -d
```
> O container iniciará o banco `torre_varsovia_db` na porta padrão `5432`.

### 2. Executar a Aplicação Spring Boot
Você pode abrir o projeto diretamente no **IntelliJ IDEA**, **VS Code** ou **Eclipse** e rodar a classe principal:
* `com.torrevarsovia.api.TorreVarsoviaApplication`

Ou via linha de comando (caso tenha o Maven instalado):
```bash
mvn spring-boot:run
```

> **Carga Inicial Automática:** Na primeira execução, o `DataInitializer` criará automaticamente:
> - **Usuário Admin:** `admin@torrevarsovia.com` | Senha: `admin123`
> - **Produto Exemplo:** *Camiseta Oficial 01 - Torre de Varsóvia* (R$ 79,90) com estoques nos tamanhos P, M, G e GG.

---

## 📡 Guia de Endpoints da API

### 🔓 1. Endpoints Públicos (Para o Frontend da Loja)

#### A. Listar Produtos Ativos
* **GET** `/api/produtos`
* **Resposta (200 OK):**
```json
[
  {
    "id": 1,
    "nome": "Camiseta Oficial 01 - Torre de Varsóvia",
    "descricao": "Camiseta em algodão penteado 100%...",
    "preco": 79.90,
    "imagemUrl": null,
    "emEstoque": true,
    "variacoes": [
      { "id": 1, "tamanho": "P", "quantidadeEstoque": 10 },
      { "id": 2, "tamanho": "M", "quantidadeEstoque": 15 },
      { "id": 3, "tamanho": "G", "quantidadeEstoque": 12 },
      { "id": 4, "tamanho": "GG", "quantidadeEstoque": 5 }
    ]
  }
]
```

#### B. Finalizar Checkout / Comprar
* **POST** `/api/checkout`
* **Cabeçalho Opcional de Idempotência:** `X-Idempotency-Key: e1a5e1cf-9bd2-496e-a3e9-74da3a41cbe1`
* **Corpo da Requisição:**
```json
{
  "clienteNome": "Fã Shoegaze",
  "clienteEmail": "fa@exemplo.com",
  "clienteTelefone": "34999999999",
  "clienteEndereco": "Rua das Flores, 123 - Uberlândia, MG",
  "itens": [
    {
      "produtoId": 1,
      "variacaoId": 2,
      "quantidade": 1
    }
  ]
}
```
* **Resposta (200 OK):**
```json
{
  "pedidoId": 1,
  "codigoReferencia": "TV-8B9A1C4D",
  "valorTotal": 79.90,
  "preferenceId": "MOCK-PREF-...",
  "initPoint": "https://sandbox.mercadopago.com.br/checkout/v1/redirect?pref_id=...",
  "status": "AGUARDANDO_PAGAMENTO"
}
```

#### C. Consultar Status do Pedido
* **GET** `/api/checkout/1/status`
* **Resposta (200 OK):**
```json
{
  "pedidoId": 1,
  "codigoReferencia": "TV-8B9A1C4D",
  "status": "AGUARDANDO_PAGAMENTO",
  "valorTotal": 79.90
}
```

#### D. Webhook do Mercado Pago
* **POST** `/api/webhooks/mercadopago?topic=payment&id=12345678`
* Notificação automática disparada pelos servidores do Mercado Pago para aprovar o pedido e atualizar o status no Postgres.

---

### 🔒 2. Endpoints Administrativos (Requer Token JWT)

#### A. Autenticação / Login
* **POST** `/api/auth/login`
* **Corpo:**
```json
{
  "email": "admin@torrevarsovia.com",
  "senha": "admin123"
}
```
* **Resposta (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tipo": "Bearer",
  "email": "admin@torrevarsovia.com",
  "role": "ROLE_ADMIN"
}
```

> **Para as rotas abaixo, envie o cabeçalho:**
> `Authorization: Bearer <seu-token-jwt>`

#### B. Upload de Imagem de Produto
* **POST** `/api/admin/upload-imagem`
* **Content-Type:** `multipart/form-data`
* **Campo do arquivo:** `arquivo`
* **Resposta (200 OK):**
```json
{
  "url": "/uploads/550e8400-e29b-41d4-a716-446655440000.png"
}
```

#### C. Cadastrar Novo Produto
* **POST** `/api/admin/produtos`
* **Corpo:**
```json
{
  "nome": "Camiseta 02 - Collapsing Tower",
  "descricao": "Edição limitada com arte em serigrafia.",
  "preco": 89.90,
  "imagemUrl": "/uploads/550e8400-e29b-41d4-a716-446655440000.png",
  "variacoes": [
    { "tamanho": "P", "quantidadeEstoque": 5 },
    { "tamanho": "M", "quantidadeEstoque": 10 },
    { "tamanho": "G", "quantidadeEstoque": 8 }
  ]
}
```

#### D. Atualizar Estoque Manualmente
* **PATCH** `/api/admin/estoque/{variacaoId}`
* **Corpo:**
```json
{
  "quantidade": 25
}
```

---

## ⚙️ Variáveis de Configuração (`application.properties`)

No arquivo `src/main/resources/application.properties`, configure quando for para produção:
- `app.mercadopago.access-token`: Seu access token do Mercado Pago (`PROD-...` ou `TEST-...`).
- `app.jwt.secret`: Chave criptográfica para assinar os tokens JWT.
- `app.cors.allowed-origins`: Endereços do seu front que podem se comunicar com a API.

