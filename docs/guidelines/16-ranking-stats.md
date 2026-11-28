# Etapa 19 — Estatísticas da comunidade

## Objetivo

Expor `GET /api/ranking/stats`, público, com números agregados sobre a mesma população elegível do ranking (etapa 14) — pensado para uma landing page ("quantos jogadores ranqueados a AAAC tem", "quais os papéis/campeões mais populares", etc.), sem precisar que o front pagine o ranking inteiro só para calcular isso no cliente.

## Decisão de escopo: quais números entram

O spec original menciona "estatísticas da landing page" sem detalhar os campos exatos. Optei por expor só agregados que já são deriváveis dos dados existentes (`RankedStats`, `PlayerStats`), sem introduzir cálculo novo:

- `totalRankedPlayers` — tamanho da mesma população do `/api/ranking` (elegível, ativo, e-mail verificado, com `RankedStats`);
- `averageWinRate` — média do win rate (`RankedStats.wins`/`losses`, mesma fonte do ranking) entre esses jogadores;
- `tierDistribution` — quantos jogadores em cada tier;
- `roleDistribution` — quantos jogadores por `PlayerStats.primaryRole` (jogadores sem partidas importadas ainda, e portanto sem `PlayerStats`, não entram nessa distribuição específica — não há papel para contar);
- `topChampions` — os 5 campeões mais jogados como "campeão mais jogado" de algum jogador (`PlayerStats.mostPlayedChampionId`), com a contagem de jogadores para cada um.

Não implementar nesta etapa:

- séries temporais (evolução do número de jogadores ao longo do tempo) — exigiria uma tabela de snapshot histórico que não existe;
- estatísticas por curso (ex.: curso com mais jogadores ranqueados) — não foi pedido, e cruzar com dados de curso do jeito errado poderia vazar informação sobre um curso pequeno com poucos alunos;
- cache — mesma decisão consciente de MVP do `/api/ranking` (etapa 14): roda direto no banco a cada request.

## Implementação

Reaproveita a mesma consulta já existente (`RiotAccountRepository.findRankingCandidates`, sem filtros) usada por `RankingService.findPosition` — a "população do ranking" já está resolvida ali, sem precisar de uma query nova. `RankingStatsService`, novo, roda essa consulta uma vez e agrega em memória (mesma decisão de performance documentada na etapa 14: volume esperado não justifica agregação via SQL).

- `RankingStatsResponse(totalRankedPlayers, averageWinRate, tierDistribution: Map<Tier, Long>, roleDistribution: Map<String, Long>, topChampions: List<ChampionPopularityEntry>)`;
- `ChampionPopularityEntry(championId, playerCount)`;
- `RankingStatsService`, injeta só `RiotAccountRepository`;
- `GET /api/ranking/stats` em `RankingController` (mesmo controller do `/api/ranking`);
- testes unitários do serviço.

## Contrato HTTP

```http
GET /api/ranking/stats
```

Resposta `200 OK`:

```json
{
  "totalRankedPlayers": 12,
  "averageWinRate": 0.53,
  "tierDistribution": { "GOLD": 5, "PLATINUM": 4, "DIAMOND": 3 },
  "roleDistribution": { "MIDDLE": 4, "JUNGLE": 3, "TOP": 2 },
  "topChampions": [
    { "championId": 103, "playerCount": 3 },
    { "championId": 238, "playerCount": 2 }
  ]
}
```

Público — adicionar em `SecurityConfig`:

```text
GET /api/ranking/stats → público
```

## Testes mínimos

- conta corretamente `totalRankedPlayers` e `averageWinRate` a partir de uma lista de candidatos;
- agrupa `tierDistribution` corretamente;
- agrupa `roleDistribution` ignorando jogadores sem `PlayerStats`;
- `topChampions` traz os 5 mais populares, ordenados por contagem decrescente, com desempate determinístico (por `championId`);
- comunidade vazia (nenhum jogador elegível) retorna zeros/mapas vazios, não erro.

## Critérios de aceite

- `GET /api/ranking/stats` acessível sem autenticação;
- os números batem com o que `GET /api/ranking` (sem filtro, todas as páginas) mostraria;
- os testes definidos para esta etapa passam.
