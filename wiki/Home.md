<p align="center"><img src="images/trv-logo.jpg" width="220" alt="Logo TRV"></p>

# Torre de Rádio de Varsóvia: site oficial e loja de merch

## O que é o sistema
Aplicação web da banda independente de shoegaze/dreampop **Torre de Rádio de Varsóvia** (Uberlândia, MG). O sistema reúne:

- **Landing page** com a identidade da banda: hero animado, ticker, músicas e lançamentos (links para Spotify e YouTube), próximos shows e galeria.
- **Loja de merch** que consulta produtos e estoque em tempo real numa API REST, com escolha de tamanho (P, M, G, GG) e aviso de esgotado.
- **Checkout integrado ao Mercado Pago**, com idempotência (`X-Idempotency-Key`) contra cobranças duplicadas e *lock* pessimista no estoque, para que dois clientes não comprem a última peça ao mesmo tempo.
- **Área administrativa (API protegida por JWT)** para a banda cadastrar produtos, repor estoque e enviar imagens.

## Motivação
A banda vendia merch só nos shows e por mensagem, sem controle de estoque nem pagamento online. Escolhemos este projeto por ser um problema real e próximo do grupo, com regras de negócio interessantes de implementar num backend orientado a objetos: estoque concorrente, idempotência de pagamento e webhooks.

## Telas do sistema
> Salve os prints em `images/` com os nomes abaixo.

| Tela | Print |
|---|---|
| Hero / página inicial | ![Hero](images/print-hero.png) |
| Músicas e shows | ![Músicas](images/print-musicas.png) |
| Loja de merch | ![Loja](images/print-loja.png) |
| Modal de checkout | ![Checkout](images/print-checkout.png) |
| Pagamento no Mercado Pago | ![Mercado Pago](images/print-mp.png) |

## Tecnologias
- **Frontend:** HTML5, CSS3 e JavaScript puro (`cliente/`)
- **Backend:** Java 17, Spring Boot 3 (Web, Data JPA, Security, Validation), JJWT, Lombok e SDK do Mercado Pago (`backend/`)
- **Banco de dados:** PostgreSQL 16, via Docker Compose
- **Gestão:** Jira (Scrum) e GitHub

## Como executar
```bash
cd backend
docker compose up -d      # PostgreSQL na porta 5433
./mvnw spring-boot:run    # API em http://localhost:8080
```
Depois abra `cliente/torre-de-radio.html` com um servidor estático (por exemplo, o Live Server na porta 5500).
