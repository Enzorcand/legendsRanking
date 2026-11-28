# AGENTS.md — AAAC Ranking (backend)

Orientações para agentes de código e pessoas que trabalham neste repositório.

## Projeto

API em Java 21, Spring Boot, PostgreSQL e Flyway. A branch principal é `master`.
O front end fica no repositório `aaac-ranking`.

- `src/main/java/portfolio/pucrs/<domínio>`: `controller`, `service`,
  `repository`, `entity`, `dto` e `exception` de cada domínio;
- `src/main/resources/db/migration`: migrations do Flyway;
- `docs/guidelines`: decisões e escopo de cada etapa;
- `docs/postman`: coleção e ambiente da API.

## Comandos

```bash
docker compose --env-file .env up -d db
./gradlew test
./gradlew bootRun    # http://localhost:8080
```

Fora do Docker, exporte as variáveis do `.env` antes (ver README).
`PucrsApplicationTests#contextLoads` precisa do Postgres no ar.

## Escopo das alterações

- Altere apenas o que faz parte da feature ou correção em andamento.
- Não refatore, renomeie, reformate nem "melhore" código fora desse escopo.
- **Problema encontrado fora do escopo:** não corrija. Deixe um comentário no
  ponto do código (`// TODO(UL-n): descrição do problema`), avise quem pediu a
  tarefa e indique a abertura de um card paralelo para resolver depois.
- **Mudança fora do escopo indispensável para a feature:** faça o mínimo,
  comente no código o motivo, informe na descrição do PR e indique um card
  paralelo se ficar algo pendente.
- Se o número do card ainda não existir, escreva `TODO(card pendente)`.

## Desenvolvimento

- Siga o padrão dos arquivos vizinhos e a divisão por domínio.
- Controllers só tratam HTTP; a regra de negócio fica nos services.
- Responda com DTOs, não com entidades.
- Trate erros pelo `GlobalExceptionHandler`.
- Toda mudança de comportamento vem com teste.
- Mudança de esquema é uma migration nova. Nunca edite uma migration já aplicada.
- Ao mudar o contrato da API, atualize a coleção do Postman, a documentação e
  avise sobre o impacto no front.
- Não adicione dependências sem combinar antes.

## Guard rails

- Nunca commite segredos, `.env` ou arquivos específicos da sua máquina.
- Não registre em log nem devolva em respostas senhas, tokens, códigos de
  verificação ou a chave da Riot.
- Endpoint novo é autenticado por padrão; torná-lo público em `SecurityConfig` é
  uma decisão explícita.
- Não exponha dados pessoais (nome completo, e-mail, curso) em endpoints
  públicos.
- Respeite os limites da Riot API e o intervalo mínimo entre sincronizações.
- Não apague dados, volumes do Docker ou branches sem pedido explícito.
- Commit e push só quando pedido. Não use `push --force` nem reescreva histórico
  sem pedido explícito.
- Antes de entregar, informe o que foi validado e o que não foi.

## Cards

As tarefas ficam no board "AAAC Ranking" no Trello, com títulos `UL-n · ...` e
tamanho máximo M. Cite o número do card na mensagem do commit.
