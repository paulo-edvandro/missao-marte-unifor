Atualizacao em 30/11/2026: o cliente real da Fase 4 foi localizado e evoluido em [cliente/](../cliente/README.md). Consulte o [registro atual de integracao](validacao-integracao-2026-11-30.md). As secoes abaixo preservam o estado historico de 28/11/2026; nao representam a disponibilidade atual das branches. Revisao humana continua pendente.

---

# Matriz de requisitos e evidências — 28/11/2026

| Requisito | Implementação | Evidência real | Estado |
| --- | --- | --- | --- |
| Java 17 / Boot 4.1.2 / Wrapper 9.8.2 | build.gradle e Wrapper | --version / clean build aprovado | concluído e verificado |
| JUnit 5 solicitado | Boot gerencia Jupiter 6.0.3 | tentativa 5.14.5 falhou em SpringExtension; 6.0.3 passou | divergência explícita, confirmação acadêmica pendente |
| Cadastro / unicidade / concorrência | usuario/ e constraint | CadastroTest 24 casos, inclusive duas requisições 201/409 | concluído e verificado |
| BCrypt / JWT / proteção padrão | auth/, SegurancaConfig | AutenticacaoTest 7 casos + CadastroTest | concluído e verificado |
| Validações / ProblemDetail / UTF-8 | validacao/, erro/, DTOs | cadastro e partidas + smoke 400/401/409 | concluído e verificado |
| Partidas / dono / histórico / paginação | partida/ | PartidasTest 32 casos | concluído e verificado |
| Ranking / melhor vitória / desempates / Top 10 | PartidaRepository, ranking/ | RankingTest 5 casos | concluído e verificado |
| H2 em memória | perfil test | ServidorApplicationTest, 1 caso | concluído e verificado |
| H2 em arquivo e reinício | properties, scripts/smoke.ps1 | HTTP real, arquivo criado, histórico preservado após reiniciar | concluído e verificado |
| Saúde pública / demais rotas protegidas | SaudeController / Security | MockMvc + HTTP 200/401 | concluído e verificado |
| Endereço/porta/diretório/segredo externos | properties / DEPLOY | loopback/porta temporária/segredo externo no smoke | configuração local verificada; acesso externo pendente |
| Docker / volume / nonroot / graceful shutdown | Dockerfile e properties | revisão de arquivos; daemon indisponível; sem teste sob carga | implementado não verificado em execução |
| Contrato / exemplos / guia / seção de relatório | docs/, requests.http, README | revisão local dos arquivos | preparados; estudo e revisão humana pendentes |
| Integração libGDX MM-09 | base cliente da equipe ausente | inventário e branches consultados; roteiro de ligação entregue | bloqueada por dependência externa |
| MM-12 Android / rede no aparelho | preparação do servidor entregue | sem aparelho/cliente/SDK validado | parte servidor preparada; integração pendente |
| Fases 1–4, telas, APK, melhoria final | responsabilidade dos colegas | nenhuma implementação nesta execução | fora do escopo |
| Revisão por colega / outra máquina / apresentação | equipe e Paulo | ainda não realizados | pendentes |

Total final: **69 testes automatizados**, zero falhas/erros/ignorados; smoke HTTP concluído. Contagem e falhas intermediárias em [validacao-servidor.md](validacao-servidor.md). Nenhuma issue foi fechada. Não confundir implementação do servidor com conclusão integral de MM-09/MM-12/MM-15.