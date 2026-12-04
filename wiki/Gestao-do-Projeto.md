# Gestão do Projeto

## Metodologia
Usamos **Scrum** adaptado à disciplina: 4 sprints curtas, com *planning* no início e *review* no fim de cada uma. O backlog e o scrum board ficam no **Jira** e o código no **GitHub**, com a branch `develop` integrada à `main` por pull request.

## Papéis
> Preencha com os integrantes. Um deles precisa ser o PO.

| Integrante | Papel | Responsabilidades |
|---|---|---|
| _Nome_ | Product Owner | Prioriza o backlog e valida as entregas |
| _Nome_ | Scrum Master | Conduz as cerimônias e remove impedimentos |
| _Nome_ | Dev Backend | API em Java/Spring, banco de dados, Mercado Pago |
| _Nome_ | Dev Frontend | HTML/CSS/JS e integração com a API |

## Números do projeto
| Item | Valor |
|---|---|
| Kick-off (workshop de requisitos) | 26/10 |
| Total de sprints | 4 |
| Sprint 1 | 28/10 a 02/11 |
| Sprint 2 | 04/11 a 11/11 (planning 03/11, review 12/11) |
| Sprint 3 | 14/11 a 22/11 (planning 13/11, review 23/11) |
| Sprint 4 | 25/11 a 29/11 (planning 24/11, review 30/11) |
| Entrega final e seminário | 02/12 |
| Histórias no backlog | 12 |
| Histórias entregues | 9 completas e 1 parcial |
| Story points planejados / entregues | _preencher com os dados do Jira_ |

```mermaid
gantt
    title Cronograma das sprints
    dateFormat  YYYY-MM-DD
    axisFormat  %d/%m
    section Scrum
    Workshop de requisitos :milestone, 2026-10-26, 0d
    Sprint 1 :s1, 2026-10-28, 2026-11-02
    Sprint 2 :s2, 2026-11-04, 2026-11-11
    Sprint 3 :s3, 2026-11-14, 2026-11-22
    Sprint 4 :s4, 2026-11-25, 2026-11-29
    Entrega final :milestone, 2026-12-02, 0d
```

### Burndown
> Exporte o gráfico de cada sprint no Jira (Relatórios → Burndown) e salve em `images/`.

| Sprint 1 | Sprint 2 | Sprint 3 | Sprint 4 |
|---|---|---|---|
| ![](images/burndown-s1.png) | ![](images/burndown-s2.png) | ![](images/burndown-s3.png) | ![](images/burndown-s4.png) |

## Transbordos
> Ajuste conforme o que aconteceu no Jira. Sugestão:

- A **tela visual de administração** (US10) foi planejada para a Sprint 4, mas só os endpoints da API ficaram prontos. A interface voltou para o backlog.
- A **integração com o Mercado Pago** levou mais tempo que o estimado, porque credenciais e webhooks exigem uma URL pública. Parte do trabalho da Sprint 3 passou para a Sprint 4.

## Backlog inicial e backlog final
| Backlog inicial | Backlog final |
|---|---|
| ![](images/backlog-inicial.png) | ![](images/backlog-final.png) |

A maior parte do que foi planejado foi executada. Ficaram de fora a página de confirmação do pedido, o cálculo de frete e a tela de administração, que viraram melhorias futuras.
