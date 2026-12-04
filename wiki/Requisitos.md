# Requisitos

## Histórias de usuário
> Confira IDs, sprints e status com o backlog do Jira antes de publicar.

| # | História | Sprint | Entregue? |
|---|---|---|---|
| US01 | Como **visitante**, quero ver uma página inicial com a identidade da banda para conhecê-la. | S1 | ✅ Sim |
| US02 | Como **visitante**, quero ver as músicas e os lançamentos com links para Spotify e YouTube para ouvir a banda. | S1 | ✅ Sim |
| US03 | Como **visitante**, quero ver os próximos shows e a galeria de fotos para acompanhar a agenda. | S2 | ✅ Sim |
| US04 | Como **cliente**, quero ver os produtos da loja com preço e imagem para escolher o que comprar. | S2 | ✅ Sim |
| US05 | Como **cliente**, quero escolher o tamanho e saber se há estoque para não comprar algo esgotado. | S3 | ✅ Sim |
| US06 | Como **cliente**, quero finalizar a compra informando meus dados para receber o produto. | S3 | ✅ Sim |
| US07 | Como **cliente**, quero pagar pelo Mercado Pago (Pix ou cartão) com segurança. | S4 | ✅ Sim |
| US08 | Como **banda**, quero que o status do pedido mude automaticamente quando o pagamento for aprovado (webhook). | S4 | ✅ Sim |
| US09 | Como **administrador**, quero fazer login para acessar funções restritas. | S4 | ✅ Sim (via API) |
| US10 | Como **administrador**, quero cadastrar produtos, repor estoque e enviar fotos. | S4 | ⚠️ Parcial: endpoints prontos, sem tela visual |
| US11 | Como **cliente**, quero ver uma página de confirmação depois de pagar. | — | ❌ Não (backlog futuro) |
| US12 | Como **cliente**, quero calcular o frete pelo CEP. | — | ❌ Não (backlog futuro) |

## Requisitos não funcionais
| ID | Requisito |
|---|---|
| RNF01 | **Consistência de estoque:** a baixa de estoque usa *lock* pessimista no banco e `@Version` (lock otimista) para não vender além do disponível em compras simultâneas. |
| RNF02 | **Idempotência:** o checkout aceita o cabeçalho `X-Idempotency-Key` e devolve a mesma resposta em requisições repetidas, sem gerar cobrança duplicada. |
| RNF03 | **Segurança:** os endpoints `/api/admin/**` exigem JWT (HMAC-SHA256, validade de 24 h) e o papel `ROLE_ADMIN`. As senhas são guardadas com BCrypt. |
| RNF04 | **Valores calculados no servidor:** o backend recalcula o total do pedido a partir do banco e ignora o preço enviado pelo cliente. |
| RNF05 | **CORS restrito** às origens do frontend configuradas. |
| RNF06 | **Validação e tratamento de erros centralizados** (`@Valid` + `GlobalExceptionHandler`), com respostas JSON padronizadas. |
| RNF07 | **Upload de imagens** limitado a 5 MB por arquivo. |
| RNF08 | **Portabilidade:** o banco de dados sobe com um único comando via Docker Compose. |
| RNF09 | **Usabilidade:** interface responsiva e fiel à identidade visual da banda. |
