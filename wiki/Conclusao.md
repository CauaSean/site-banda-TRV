# Conclusão

## Lições aprendidas
**Processo**
- Quebrar as histórias em tarefas pequenas e estimadas deixou as plannings mais realistas e facilitou acompanhar o progresso pelo scrum board.
- As reviews no fim de cada sprint obrigaram o time a sempre ter algo funcionando para mostrar, o que reduziu a integração de última hora.
- Ter um PO priorizando o backlog ajudou a cortar escopo (frete, tela de admin) sem comprometer o MVP.

**Desenvolvimento**
- Uma arquitetura em camadas com services coesos facilitou a evolução da API sprint a sprint.
- Problemas reais de e-commerce, como concorrência no estoque e requisições duplicadas, exigem soluções no backend (locks, transações e idempotência), não apenas no frontend.
- Integrações externas (Mercado Pago e webhooks) precisam de mais tempo de estimativa por depender de credenciais, ambiente de teste e URL pública.

## Dificuldades encontradas
- Configurar credenciais e webhooks do Mercado Pago em ambiente local (foi preciso usar túnel como o ngrok).
- Garantir a consistência do estoque em compras simultâneas.
- Conciliar o ritmo das sprints com outras disciplinas, o que gerou transbordo de tarefas entre sprints.
- _Acrescente aqui as dificuldades específicas do grupo._

## Trabalhos futuros
- Página de confirmação do pedido.
- Cálculo de frete por CEP.
- Painel visual de administração para a banda.
- E-mails transacionais e testes automatizados.
