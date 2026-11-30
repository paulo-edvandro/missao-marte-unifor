Atualizacao em 30/11/2026: o cliente real da Fase 4 foi localizado e evoluido em [cliente/](../cliente/README.md). Consulte o [registro atual de integracao](validacao-integracao-2026-11-30.md). As secoes abaixo preservam o estado historico de 28/11/2026; nao representam a disponibilidade atual das branches. Revisao humana continua pendente.

---

# Progresso da implementação de Paulo

## Estado em 28/11/2026

- Branch: `feat/servidor-base`; HEAD inicial `b763e7fc089a5ecaffad183ae1f51cc3fc65300f`.
- Base mínima local da sessão anterior preservada e continuada. Sem alterações de terceiros identificadas.
- Java e javac efetivos: Temurin 17.0.21; JAVA_HOME e PATH conferidos.
- Fonte oficial consultada: `marcelobezerra-dotcom/T200-ProjArqSist`, commit `d16cdaad47f0a5aad6a133fea2444bd91417801d`, igual ao registrado na preparação. AVA, README/enunciado da Fase 5 e requisitos do servidor na Fase 6. Não foram copiadas soluções.
- Issues #7, #8, #9, #12 e #15 lidas; todas abertas. Revisão humana continua pendente.
- Cliente ausente: inventário local e branches remotas (somente main, no commit documental) não contêm Fase 4 da equipe. MM-09 permanece bloqueada por essa dependência; servidor segue independente.
- Processos Java preexistentes: 2980, 11784, 15352, 16388; não serão encerrados.

## Plano e próximo passo

1. Contrato/build e cadastro com constraint no banco.
2. JWT HS256, erros e validações.
3. Partidas, histórico e ranking com desempates completos.
4. Saúde/configuração para distribuição e smoke test real isolado.
5. Revisão crítica, matriz de evidências, guia de estudo e commits locais.

Blocos independentes 1–5 implementados e verificados. Build final: 69 testes aprovados. Smoke HTTP completo, persistência após reinício e encerramento dos próprios processos confirmados. Material de estudo, contrato e roteiro de integração entregues. Integração segue bloqueada pela ausência do cliente.

## Decisões de contrato

- Nomes ASCII `[A-Za-z0-9_-]`, 3–20; normalização `Locale.ROOT`.
- Datas UTC ISO-8601; paginação começa em zero, tamanho padrão 10, limite 50; parâmetros inválidos retornam 400.
- Ranking global, desempate final por id crescente após pontuação, duração e data.
- Campo desconhecido ignorado (inclusive usuario); valores numéricos devem ser inteiros JSON.
- Modo convidado preservado como requisito de integração do enunciado específico/AVA; nenhuma regra de jogo alterada.
- Antecipar apenas requisitos de servidor da Fase 6 no build independente: GET /api/saude público, configuração de rede, Dockerfile e DEPLOY; sem duplicar fase Android.

## Registro de retomada e resultado

Após interrupção por limite de uso, retomado do código existente, sem duplicar implementação. JUnit 5.14.5 foi tentado: SpringExtension apresentou NoSuchMethodError; restaurado Jupiter 6.0.3 gerenciado pelo Boot 4.1.2. Divergência acadêmica documentada. Corrigido sub JWT fora do intervalo Long; adicionados testes de sub inválido, token sem assinatura e cadastro concorrente. Build completo: sucesso, 69 casos. Falhas de Jackson, política PowerShell e asserção/timeout do smoke registradas em validacao-servidor.md.

Smoke final: sucesso em cadastro/conflito/login/partida/histórico/ranking/erro e reinício com arquivo temporário. Docker cliente existe, mas daemon não está acessível; container não foi executado. anterior/ comparado por SHA256 e status, intacto. Próximo passo externo: Paulo revisar os commits locais e estudar o guia; Lucas/Emerson disponibilizarem cliente da Fase 4 para MM-09. Sem push, PR, merge ou alteração de issues. Nenhuma decisão de regra do jogo foi tomada nesta implementação.