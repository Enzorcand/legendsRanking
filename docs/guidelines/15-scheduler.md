# Etapa 18 — Scheduler automático

## Objetivo

Manter elo, partidas e estatísticas de todas as contas Riot vinculadas razoavelmente em dia sem depender do usuário chamar `POST /api/me/riot-account/sync` (etapa 17) manualmente — um job periódico varre todas as contas vinculadas e sincroniza as que precisam.

## Escopo

Implementar apenas:

- `@EnableScheduling` na aplicação;
- `RiotAccountSyncScheduler` — `@Component` com um método `@Scheduled(cron = ...)` que busca os ids de todas as `RiotAccount` e chama, para cada uma, o mesmo mecanismo de sincronização da etapa 17;
- `RiotAccountService.syncIfDue(Long riotAccountId)` — variante do `syncAccount` pensada para o job: reaproveita o mesmo cooldown de 2 minutos (`lastSyncedAt`) só para não ressincronizar uma conta que acabou de ser sincronizada manualmente segundos antes do job rodar, mas, diferente do `syncAccount`, nunca lança exceção — conta não encontrada ou dentro do cooldown apenas retorna `false` (pulada), e falhas de Riot API por etapa (ranked/matches/player stats) são capturadas e logadas individualmente, do mesmo jeito que o vínculo inicial (etapa 09/13) já faz. Um job em lote não pode parar (nem falhar silenciosamente todo o resto) por causa de uma conta problemática;
- cron configurável via `riot.sync.scheduler.cron` (default a cada 6 horas: `0 0 */6 * * *`) e liga/desliga via `riot.sync.scheduler.enabled` (default `true`) — evita rodar em ambientes onde não faz sentido (ex.: um teste de integração futuro) sem precisar comentar código;
- teste unitário do scheduler (usando um `Clock`/mock não é necessário — só verificar que ele itera os ids retornados pelo repositório e delega para o service) e do novo método do service.

Não implementar nesta etapa:

- fila/paralelismo entre contas — sincroniza uma de cada vez, sequencialmente, igual ao fluxo manual; não há volume que justifique complexidade extra nesta fase;
- rate limiting explícito entre chamadas à Riot API — a chave de desenvolvimento tem limites baixos (20 req/s, 100 req/2min); com poucos usuários de teste isso não é um problema ainda, mas fica registrado como risco conhecido para quando a base crescer (etapa 20 trata segurança/rate limiting de forma mais ampla);
- métricas/observabilidade do job (contagem de sucessos/falhas em um endpoint, por exemplo) — só logging, como o resto do projeto já faz.

## Contrato

Não é um endpoint HTTP — é um job interno. Nenhuma rota nova, nenhuma mudança em `SecurityConfig`.

## Testes mínimos

- `RiotAccountService.syncIfDue`: sincroniza e atualiza `lastSyncedAt` quando a conta está fora do cooldown, retornando `true`;
- `RiotAccountService.syncIfDue`: pula (retorna `false`, não chama nenhum sync) quando a conta foi sincronizada há menos de 2 minutos;
- `RiotAccountService.syncIfDue`: retorna `false` sem lançar exceção quando o id não existe mais (conta desvinculada entre a listagem e o processamento);
- `RiotAccountService.syncIfDue`: uma falha em qualquer uma das três etapas de sync não impede as outras nem propaga exceção;
- `RiotAccountSyncScheduler`: busca todas as contas do repositório e chama `syncIfDue` para cada uma.

## Critérios de aceite

- rodando a aplicação real, o job dispara no cron configurado e sincroniza as contas vinculadas (verificável reduzindo o cron para um intervalo curto durante o teste manual e observando os logs / `last_synced_at` no banco);
- uma conta com Riot API indisponível não interrompe a sincronização das demais;
- os testes definidos para esta etapa passam.
