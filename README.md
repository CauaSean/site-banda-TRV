# 🗼 Torre de Rádio de Varsóvia — Landing Page & E-commerce

> *"o sol pinta retratos de um futuro que nunca existiu."*

Plataforma oficial da banda independente de shoegaze / dreampop **Torre de Rádio de Varsóvia** (Uberlândia, MG), contando com landing page imersiva e loja oficial de merchandising integrada a um backend robusto em **Java Spring Boot**, **PostgreSQL** e **Mercado Pago**.

![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![Java 17](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot 3](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Mercado Pago](https://img.shields.io/badge/Mercado_Pago-009EE3?style=for-the-badge&logo=mercadopago&logoColor=white)

---

## 📻 Sobre o Projeto

O projeto foi concebido com uma identidade visual analógica, crua e sombria, alinhada à sonoridade shoegaze e à história da icônica **Torre de Konstantynów (Varsóvia)** — a maior estrutura já construída na Terra até o seu trágico colapso em 1991.

### ⚡ Principais Funcionalidades

- **Hero Dinâmico:** Animação de ondas de transmissão em SVG geradas puramente via CSS.
- **Ticker de Texto Contínuo:** Faixa animada no estilo letreiro analógico.
- **Música & Lançamentos:** Tracklist dos principais singles com links para Spotify e YouTube.
- **Próximos Shows & Galeria:** Seção de eventos e fotos com estética Polaroid.
- **Loja de Merch Dinâmica:**
  - Consulta de produtos e estoques em tempo real via API REST.
  - Seleção de tamanhos (`P`, `M`, `G`, `GG`) com feedback de disponibilidade e esgotamento.
  - Modal de compra integrado com **Mercado Pago**.
  - **Idempotência (`X-Idempotency-Key`):** Blindagem contra cobranças repetidas ou cliques duplos.
  - **Controle de Concorrência:** Lock pessimista no banco de dados para evitar que dois compradores comprem a última peça simultaneamente.
- **Área Administrativa (API Protegida):** Endpoints com autenticação JWT para a banda gerenciar produtos, estoque e fotos.

---

## 🛠️ Tecnologias e Arquitetura

### Frontend
- **HTML5 & CSS3 Puro:** Variáveis CSS (`custom properties`), gradientes radiais, flexbox, grid e animações `@keyframes` sem frameworks pesados.
- **JavaScript Vanilla (`merch.js`):** Consumo assíncrono da API REST, controle do modal de checkout e comunicação com o gateway.
- **Tipografia:** Google Fonts (*Barlow Condensed*, *Special Elite* e *Inter*).

### Backend (`/backend`)
- **Java 17 & Spring Boot 3.3**
- **Spring Security & JWT:** Autenticação sem estado para administradores.
- **Spring Data JPA & Hibernate:** Mapeamento relacional com carga automática de dados (`DataInitializer`).
- **PostgreSQL 16:** Persistência de dados, transações atômicas e histórico de pedidos.
- **Mercado Pago SDK:** Geração de preferências de pagamento e recepção de Webhooks.
- **Lombok:** Redução de código boilerplate.

---

## 🚀 Como Executar Localmente

### 1. Iniciar o Banco de Dados (PostgreSQL)
Você pode usar o PostgreSQL já instalado na sua máquina ou rodar via Docker:
```bash
cd backend
docker compose up -d
```

### 2. Iniciar o Backend Java
Na sua IDE preferida (IntelliJ IDEA, VS Code ou Eclipse):
- Abra o projeto na pasta `backend/`.
- Execute a classe principal `com.torrevarsovia.api.TorreVarsoviaApplication`.

Ou pelo terminal com Maven:
```bash
cd backend
mvn spring-boot:run
```
> O servidor iniciará em `http://localhost:8080` e criará automaticamente as tabelas e o produto de teste.

### 3. Abrir o Frontend
Abra o arquivo principal diretamente no navegador ou via **Live Server**:
```text
Torre de Rádio de Varsóvia — Shoegaze de Uberlândia.html
```

---

## 🔗 Redes e Links Oficiais da Banda

- 🎧 [Spotify](https://open.spotify.com/artist/39Z9DFKiITH9SAUDe2Qmwd)
- 📺 [YouTube](https://www.youtube.com/@torrederadiodevarsovia)
- 📸 [Instagram (@torrederadiovarsovia)](https://www.instagram.com/torrederadiovarsovia)

---

<p align="center">© Torre de Rádio de Varsóvia · Uberlândia, MG</p>
