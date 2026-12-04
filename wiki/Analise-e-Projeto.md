# Análise e Projeto do Software

## 1. Projeto arquitetural
O sistema segue uma arquitetura **cliente-servidor**. O frontend é estático (HTML/CSS/JS) e consome uma **API REST** em Spring Boot. A API segue o padrão **em camadas** (Controller → Service → Repository → banco de dados) e integra com o Mercado Pago tanto na criação do pagamento quanto no recebimento de webhooks.

```mermaid
flowchart LR
    U([Visitante / Cliente]) --> FE
    A([Admin da banda]) -->|JWT| API

    subgraph Navegador
      FE[Frontend<br/>HTML + CSS + JS<br/>merch.js]
    end

    subgraph Backend [Backend: Spring Boot]
      API[Controllers REST]
      SEC[Spring Security<br/>Filtro JWT]
      SVC[Services<br/>regras de negócio]
      REPO[Repositories<br/>Spring Data JPA]
      API --> SEC --> SVC --> REPO
    end

    FE -->|HTTP/JSON| API
    REPO --> DB[(PostgreSQL 16)]
    SVC -->|SDK: preferência de pagamento| MP[Mercado Pago]
    MP -->|Webhook de pagamento| API
    FE -->|Redireciona para o checkout| MP
    SVC --> FS[(Disco: /uploads)]
```

### Camadas
| Camada | Pacote | Responsabilidade |
|---|---|---|
| Apresentação (API) | `controller` | Recebe as requisições HTTP, valida os DTOs e devolve JSON |
| Segurança | `security`, `config` | Filtro JWT, `SecurityConfig`, CORS |
| Negócio | `service` | Estoque, cálculo do pedido, checkout, idempotência, pagamentos |
| Persistência | `repository` | Acesso ao banco via Spring Data JPA |
| Domínio | `domain.entity`, `domain.enums` | Entidades JPA e enums |
| Transferência | `dto` | Objetos de entrada e saída da API (records) |
| Erros | `exception` | Exceções de negócio e `GlobalExceptionHandler` |

## 2. Projeto de componentes

### 2.1 Diagrama de pacotes
```mermaid
flowchart TB
    controller --> service
    controller --> dto
    service --> repository
    service --> domain
    service --> dto
    service --> exception
    repository --> domain
    security --> repository
    config --> security
    config --> repository

    subgraph domain
      entity
      enums
    end
```

### 2.2 Diagrama de componentes
```mermaid
flowchart LR
    subgraph Frontend
      LP[Landing page]
      LOJA[Loja / merch.js]
    end

    subgraph API
      PPC[ProdutoPublicController]
      CC[CheckoutController]
      WC[MercadoPagoWebhookController]
      AC[AdminController]
      AUC[AuthController]
      PC[PaymentController]

      PS[ProdutoService]
      PDS[PedidoService]
      CPS[CalculadoraPedidoService]
      ES[EstoqueService]
      IS[IdempotenciaService]
      MPS[MercadoPagoService]
      PAY[PaymentService]
      AS[AuthService]
      US[UploadService]
      JWT[JwtService]
    end

    LOJA --> PPC --> PS
    LOJA --> CC --> PDS
    PDS --> CPS
    PDS --> ES
    PDS --> IS
    PDS --> MPS
    WC --> PDS
    WC --> ES
    AC --> PS
    AC --> ES
    AC --> US
    AUC --> AS --> JWT
    PC --> PAY
```

| Componente | Responsabilidade |
|---|---|
| `ProdutoPublicController` | `GET /api/produtos` e `GET /api/produtos/{id}`: catálogo público com estoque por tamanho |
| `CheckoutController` | `POST /api/checkout` (com `X-Idempotency-Key`) e `GET /api/checkout/{id}/status` |
| `MercadoPagoWebhookController` | `POST /api/webhooks/mercadopago`: atualiza o status do pedido |
| `AdminController` | `POST /api/admin/produtos`, `PATCH /api/admin/estoque/{id}`, `POST /api/admin/upload-imagem` |
| `AuthController` | `POST /api/auth/login`: devolve o token JWT |
| `PaymentController` | `POST /v1/payments`: pagamento direto via SDK |
| `PedidoService` | Orquestra o checkout: valida, reserva estoque, cria o pedido e a preferência no Mercado Pago |
| `CalculadoraPedidoService` | Recalcula preços e subtotais a partir do banco |
| `EstoqueService` | Baixa de estoque com *lock* pessimista, estorno e reposição |
| `IdempotenciaService` | Guarda e reaproveita a resposta de cada chave de idempotência |
| `MercadoPagoService` | Cria a preferência de pagamento (`preferenceId`, `initPoint`) |
| `AuthService` / `JwtService` | Autenticação e emissão/validação de tokens |
| `UploadService` | Salva imagens de produtos em disco |

### 2.3 Diagrama de classes (domínio)
```mermaid
classDiagram
    class Produto {
      Long id
      String nome
      String descricao
      BigDecimal preco
      String imagemUrl
      boolean ativo
      LocalDateTime dataCriacao
    }
    class VariacaoEstoque {
      Long id
      String tamanho
      Integer quantidadeEstoque
      Long versao
    }
    class Pedido {
      Long id
      String codigoReferencia
      StatusPedido status
      BigDecimal valorTotal
      String clienteNome
      String clienteEmail
      String clienteTelefone
      String clienteEndereco
      String chaveIdempotencia
      String mpPreferenceId
      String mpPaymentId
      LocalDateTime dataCriacao
    }
    class ItemPedido {
      Long id
      Integer quantidade
      BigDecimal precoUnitario
      BigDecimal subtotal
    }
    class Usuario {
      Long id
      String email
      String senha
      Role role
      LocalDateTime dataCriacao
    }
    class ChaveIdempotencia {
      String chave
      String corpoResposta
      Integer statusHttp
      LocalDateTime dataCriacao
    }
    class StatusPedido {
      <<enumeration>>
      CRIADO
      AGUARDANDO_PAGAMENTO
      PAGO
      CANCELADO
      FALHA
    }
    class Role {
      <<enumeration>>
      ROLE_ADMIN
      ROLE_CLIENTE
    }

    Produto "1" *-- "0..*" VariacaoEstoque : variacoes
    Pedido "1" *-- "1..*" ItemPedido : itens
    ItemPedido "0..*" --> "1" Produto
    ItemPedido "0..*" --> "1" VariacaoEstoque
    Pedido --> StatusPedido
    Usuario --> Role
```

### 2.4 Diagrama de classes (serviços do checkout)
```mermaid
classDiagram
    class CheckoutController {
      +criar(CheckoutRequest, String idempotencyKey) CheckoutResponse
      +status(Long id)
    }
    class PedidoService {
      +processarCheckout(CheckoutRequest, String) CheckoutResponse
      +buscarPorId(Long) Pedido
      +buscarPorReferencia(String) Pedido
      +atualizarStatusPagamento(String, StatusPedido, String)
    }
    class CalculadoraPedidoService {
      +calcularEValidarItens(List~ItemCheckoutRequest~) CalculoResultado
    }
    class EstoqueService {
      +decrementarEstoqueComLock(Long, Integer) VariacaoEstoque
      +estornarEstoque(Long, Integer)
      +atualizarEstoque(Long, Integer) VariacaoEstoque
    }
    class IdempotenciaService {
      +buscarResposta(String, Class) Optional
      +salvarResposta(String, Object, int)
    }
    class MercadoPagoService {
      +criarPreferencia(Pedido) PreferenciaResultado
    }
    CheckoutController --> PedidoService
    PedidoService --> CalculadoraPedidoService
    PedidoService --> EstoqueService
    PedidoService --> IdempotenciaService
    PedidoService --> MercadoPagoService
    PedidoService ..> PedidoRepository
    EstoqueService ..> VariacaoEstoqueRepository
    IdempotenciaService ..> ChaveIdempotenciaRepository
```

### 2.5 Diagrama de sequência: compra
```mermaid
sequenceDiagram
    actor C as Cliente
    participant FE as Frontend (merch.js)
    participant API as CheckoutController
    participant PS as PedidoService
    participant IS as IdempotenciaService
    participant ES as EstoqueService
    participant DB as PostgreSQL
    participant MP as Mercado Pago

    C->>FE: Escolhe tamanho e clica em Comprar
    FE->>API: POST /api/checkout + X-Idempotency-Key
    API->>PS: processarCheckout()
    PS->>IS: buscarResposta(chave)
    alt chave já processada
        IS-->>API: resposta salva
    else chave nova
        PS->>ES: decrementarEstoqueComLock()
        ES->>DB: SELECT ... FOR UPDATE / UPDATE
        PS->>DB: salva Pedido (AGUARDANDO_PAGAMENTO)
        PS->>MP: criarPreferencia()
        MP-->>PS: preferenceId + initPoint
        PS->>IS: salvarResposta()
    end
    API-->>FE: initPoint
    FE->>MP: redireciona o cliente
    C->>MP: paga (Pix/cartão)
    MP->>API: POST /api/webhooks/mercadopago
    API->>PS: atualizarStatusPagamento(PAGO)
```

### 2.6 Diagrama de estados do pedido
```mermaid
stateDiagram-v2
    [*] --> CRIADO
    CRIADO --> AGUARDANDO_PAGAMENTO : preferência criada
    AGUARDANDO_PAGAMENTO --> PAGO : webhook approved
    AGUARDANDO_PAGAMENTO --> CANCELADO : rejeitado/cancelado (estoque estornado)
    CRIADO --> FALHA : erro no Mercado Pago (estoque estornado)
    PAGO --> [*]
    CANCELADO --> [*]
    FALHA --> [*]
```

### 2.7 Diagrama de implantação
```mermaid
flowchart LR
    subgraph Cliente [Máquina do usuário]
      BR[Navegador]
    end
    subgraph Servidor [Servidor / máquina local]
      WEB[Servidor estático<br/>:5500<br/>cliente/]
      JVM[JVM 17<br/>torre-varsovia-api.jar<br/>:8080]
      subgraph Docker
        PG[(postgres:16<br/>:5433)]
      end
      UP[(./uploads)]
    end
    MPC[(Mercado Pago<br/>nuvem)]

    BR -->|HTTP| WEB
    BR -->|REST/JSON| JVM
    JVM -->|JDBC| PG
    JVM --> UP
    JVM -->|HTTPS SDK| MPC
    MPC -->|Webhook HTTPS| JVM
```

## 3. Propriedades de projeto
- **Separação de responsabilidades / alta coesão:** cada service cuida de uma única regra (`EstoqueService`, `CalculadoraPedidoService`, `IdempotenciaService`), e o `PedidoService` apenas orquestra.
- **Baixo acoplamento:** os controllers dependem de services injetados por construtor, e a persistência fica isolada atrás de interfaces `JpaRepository`.
- **Encapsulamento do domínio:** os DTOs (records) separam o contrato da API das entidades JPA, que nunca são expostas diretamente.
- **Tratamento de erros centralizado:** exceções de negócio (`EstoqueInsuficienteException`, `NegocioException`, `RecursoNaoEncontradoException`) viram respostas HTTP no `GlobalExceptionHandler`.
- **Consistência transacional:** a baixa de estoque e a criação do pedido rodam na mesma transação (`@Transactional`), com *lock* pessimista e `@Version` em `VariacaoEstoque`.

> Dica: cole aqui trechos de `EstoqueService.decrementarEstoqueComLock` e `PedidoService.processarCheckout` para ilustrar essas propriedades.

## 4. Sketches (opcional)
> Se o grupo fez esboços das telas (papel, Figma), adicione-os em `images/` e explique em que momento foram usados.
